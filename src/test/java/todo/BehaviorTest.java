package todo;

import java.time.*;
import java.util.*;
import todo.model.*;
import todo.repository.*;
import todo.service.*;

public class BehaviorTest {
    static int checks;
    static final class MutableClock extends Clock {
        LocalDate date = LocalDate.of(2030,1,1);
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return this; }
        public Instant instant() { return date.atStartOfDay(getZone()).toInstant(); }
    }
    static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
        checks++;
    }
    static void reject(Runnable call, String expected) {
        try { call.run(); throw new AssertionError("Expected rejection: " + expected); }
        catch(RuleViolation e) { check(e.getMessage().contains(expected), "Wrong error: " + e.getMessage()); }
    }
    static TaskDraft draft(String title, Priority p, LocalDate date) { return new TaskDraft(title,p,date); }
    public static void main(String[] args) {
        AccountStore accounts = new AccountStore();
        Session session = new Session();
        MutableClock clock = new MutableClock();
        AuthService auth = new AuthService(accounts, session, new PasswordHasher());
        ListRepository lists = new ListStore();
        TaskRepository tasks = new TaskStore();
        TodoService todo = new TodoService(new ListService(lists, tasks, session),
            new TaskService(lists, tasks, session, clock));
        // 1–3: registration, authentication, logout, all member operations guarded
        reject(() -> auth.register("  ", "password"), "الزامی");
        reject(() -> auth.register("alice", "short"), "۸");
        auth.register("  alice ", "password");
        check(!accounts.findByUsername("alice").orElseThrow().passwordHash().contains("password"), "hash stored");
        reject(() -> auth.register("alice ", "password"), "تکراری");
        reject(() -> auth.login("alice", "wrong"), "نادرست");
        check(!auth.loggedIn(), "failed login stays guest");
        auth.login("alice", "password");
        check(auth.loggedIn(), "login");
        auth.logout();
        for (Runnable action : List.<Runnable>of(
            () -> todo.createList("X"), () -> todo.listLists(), () -> todo.deleteList(1),
            () -> todo.addTask(1,draft("x",Priority.LOW,null)), () -> todo.listTasks(1),
            () -> todo.editFields(1,"x",null,null,false), () -> todo.changeStatus(1,true),
            () -> todo.deleteTask(1,true), () -> todo.overdue())) reject(action,"وارد");
        auth.login("alice","password");
        // 4–6: list validation, empty lists and deletion
        check(todo.listLists().isEmpty(),"empty lists");
        reject(() -> todo.createList(" "), "۱");
        reject(() -> todo.createList("x".repeat(41)), "40");
        long a = todo.createList("  Work ").id();
        long b = todo.createList("B").id();
        long c = todo.createList("x".repeat(40)).id();
        reject(() -> todo.createList("Work "), "تکراری");
        check(todo.listLists().get(0).name().equals("Work"), "trim list");
        check(todo.listLists().stream().allMatch(l -> l.remaining()==0),"zero counts");
        todo.deleteList(c);
        reject(() -> todo.listTasks(c),"مورد یافت نشد");
        reject(() -> todo.deleteList(9999),"مورد یافت نشد");
        // 7–8: task validation, duplicate titles, optional deadline and boundaries
        check(todo.listTasks(a).isEmpty(),"empty tasks");
        reject(() -> todo.addTask(a,draft(" ",Priority.LOW,null)), "عنوان");
        reject(() -> todo.addTask(a,draft("x".repeat(81),Priority.LOW,null)), "80");
        reject(() -> todo.addTask(a,draft("x",null,null)), "اولویت");
        reject(() -> todo.addTask(a,draft("x",Priority.LOW,clock.date.minusDays(1))),"امروز");
        check(todo.listTasks(a).isEmpty(),"invalid task creates nothing");
        Task t1=todo.addTask(a,draft(" same ",Priority.HIGH,clock.date));
        Task t2=todo.addTask(b,draft("same",Priority.LOW,clock.date));
        Task t3=todo.addTask(a,draft("same",Priority.MEDIUM,null));
        Task t4=todo.addTask(a,draft("x".repeat(80),Priority.LOW,clock.date.plusDays(1)));
        check(!t1.done() && t1.title().equals("same") && t3.due()==null,"initial fields");
        check(t1.id()!=t2.id() && t1.id()!=t3.id(),"unique task IDs and duplicate title allowed");
        check(todo.listLists().get(0).remaining()==3,"remaining count");
        reject(() -> todo.deleteList(a),"خالی نیست");
        // 9: atomic edit, remove due date and completed rule
        reject(() -> todo.editFields(t1.id(),"new",Priority.LOW,clock.date.minusDays(1),true),"امروز");
        check(todo.getTask(t1.id()).equals(t1),"atomic edit");
        Task edited=todo.editFields(t3.id(),"updated",Priority.HIGH,clock.date.plusDays(1),true);
        check(edited.title().equals("updated") && edited.priority()==Priority.HIGH,"valid edit");
        check(todo.editFields(t3.id(),null,null,null,true).due()==null,"remove deadline");
        // 10–11: status, repeated status, counts, cancellation/deletion
        todo.changeStatus(t1.id(),true);
        reject(() -> todo.changeStatus(t1.id(),true),"یکسان");
        reject(() -> todo.editFields(t1.id(),"z",null,null,false),"ویرایش");
        check(todo.listLists().get(0).remaining()==2,"count updated");
        todo.changeStatus(t1.id(),false);
        check(todo.listLists().get(0).remaining()==3,"reopen count");
        check(!todo.deleteTask(t3.id(),false) && todo.getTask(t3.id()).id()==t3.id(),"cancel preserves");
        check(todo.deleteTask(t3.id(),true),"delete open");
        reject(() -> todo.getTask(t3.id()),"مورد یافت نشد");
        todo.changeStatus(t4.id(),true);
        check(todo.deleteTask(t4.id(),true),"delete completed");
        todo.changeStatus(t2.id(),true);
        reject(() -> todo.deleteList(b),"خالی نیست");
        // 12: today is not overdue; sorting by date then ID across lists
        todo.changeStatus(t2.id(),false);
        Task t5=todo.addTask(b,draft("later",Priority.HIGH,clock.date.plusDays(1)));
        Task t6=todo.addTask(b,draft("done",Priority.HIGH,clock.date));
        todo.changeStatus(t6.id(),true);
        Task t7=todo.addTask(b,draft("no date",Priority.HIGH,null));
        check(todo.overdue().isEmpty(),"today not overdue");
        clock.date=clock.date.plusDays(2);
        var late=todo.overdue();
        check(late.stream().map(x -> x.task().id()).toList().equals(List.of(t1.id(),t2.id(),t5.id())),"overdue sorted and filtered");
        check(late.get(0).listName().equals("Work") && late.get(1).listName().equals("B"),"overdue list names");
        // Foreign and missing IDs are indistinguishable and cannot mutate anything
        auth.logout(); auth.register("bob","password"); auth.login("bob","password");
        check(todo.listLists().isEmpty() && todo.overdue().isEmpty(),"isolated results");
        todo.createList("Work");
        for (Runnable action : List.<Runnable>of(() -> todo.deleteList(a), () -> todo.listTasks(a),
            () -> todo.addTask(a,draft("z",Priority.LOW,null)), () -> todo.getTask(t1.id()),
            () -> todo.editFields(t1.id(),"z",null,null,false), () -> todo.changeStatus(t1.id(),true),
            () -> todo.deleteTask(t1.id(),true))) reject(action,"مورد یافت نشد");
        auth.logout(); auth.login("alice","password");
        check(todo.getTask(t1.id()).equals(t1) && todo.overdue().size()==3,"foreign attempts unchanged");
        System.out.println("PASS: " + checks + " acceptance checks across stories 1–12");
        ListRepository failing = new ListRepository() {
            public Optional<TodoList> findById(long id) { throw new DataAccessException("offline"); }
            public List<TodoList> findByOwner(long owner) { throw new DataAccessException("offline"); }
            public TodoList create(long owner,String name) { throw new DataAccessException("offline"); }
            public void delete(long id) { throw new DataAccessException("offline"); }
        };
        try {
            new ListService(failing, tasks, session).all();
            throw new AssertionError("Storage failure must not look like an empty result");
        } catch (DataAccessException expected) {
            System.out.println("PASS: infrastructure failure is distinct from empty query");
        }
    }
}
