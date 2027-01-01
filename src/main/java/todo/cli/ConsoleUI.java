package todo.cli;

import todo.model.*;
import todo.service.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

public final class ConsoleUI {
    private final AuthService auth;
    private final TodoService todo;
    private final Scanner input;
    private final PrintStream out;

    public ConsoleUI(AuthService auth, TodoService todo, Scanner input, PrintStream out) {
        this.auth = auth;
        this.todo = todo;
        this.input = input;
        this.out = out;
    }

    public void run() {
        out.println("=== To Do List | مدیریت کارهای روزانه ===");
        while (input.hasNextLine()) {
            out.println(auth.loggedIn() ?
                "3 خروج از حساب | 4 ایجاد فهرست | 5 فهرست‌ها | 6 حذف فهرست | 7 افزودن کار\n8 نمایش کارها | 9 ویرایش | 10 وضعیت | 11 حذف کار | 12 عقب‌افتاده | 0 پایان" :
                "1 ثبت‌نام | 2 ورود | 0 پایان");
            try {
                String command = ask("انتخاب");
                if (command.equals("0")) return;
                if (!auth.loggedIn() && Arrays.asList("4","5","6","7","8","9","10","11","12").contains(command))
                    throw new RuleViolation("ابتدا وارد حساب شوید");
                dispatch(command);
            } catch (RuleViolation e) {
                out.println("خطا: " + e.getMessage());
            } catch (StorageFailure e) {
                out.println("خطا: دسترسی به داده‌ها ممکن نیست");
            } catch (NoSuchElementException e) {
                return;
            } catch (NumberFormatException e) {
                out.println("خطا: شناسه نامعتبر است");
            } catch (DateTimeParseException e) {
                out.println("خطا: تاریخ میلادی معتبر به شکل YYYY-MM-DD وارد کنید");
            }
        }
    }

    private void dispatch(String command) {
        switch (command) {
            case "1" -> { auth.register(ask("نام کاربری"), ask("رمز عبور")); out.println("ثبت‌نام موفق"); }
            case "2" -> { auth.login(ask("نام کاربری"), ask("رمز عبور")); out.println("ورود موفق"); }
            case "3" -> { auth.logout(); out.println("خروج موفق"); }
            case "4" -> out.println("فهرست ایجاد شد: " + todo.createList(ask("نام")).id());
            case "5" -> {
                var lists = todo.listLists();
                if (lists.isEmpty()) out.println("فهرستی وجود ندارد");
                lists.forEach(l -> out.printf("%d | %s | باقی‌مانده: %d%n", l.id(), l.name(), l.remaining()));
            }
            case "6" -> { todo.deleteList(id("شناسه فهرست")); out.println("فهرست حذف شد"); }
            case "7" -> {
                long listId = id("شناسه فهرست");
                todo.listTasks(listId); // Verify access before requesting additional data.
                TaskDraft draft = new TaskDraft(ask("عنوان"), priority(ask("اولویت (1 کم/2 متوسط/3 زیاد)")),
                    date(ask("مهلت YYYY-MM-DD (خالی = بدون مهلت)")));
                out.println("کار ایجاد شد: " + todo.addTask(listId, draft).id());
            }
            case "8" -> {
                var tasks = todo.listTasks(id("شناسه فهرست"));
                if (tasks.isEmpty()) out.println("فهرست خالی است");
                tasks.forEach(this::printTask);
            }
            case "9" -> {
                long taskId = id("شناسه کار");
                Task old = todo.getTask(taskId);
                if (old.done()) throw new RuleViolation("کار انجام‌شده قابل ویرایش نیست");
                printTask(old);
                String title = ask("عنوان جدید (خالی = بدون تغییر)");
                String p = ask("اولویت جدید 1/2/3 (خالی = بدون تغییر)").strip();
                String d = ask("مهلت جدید YYYY-MM-DD (خالی = بدون تغییر، - = حذف)").strip();
                todo.editFields(taskId, title.isEmpty() ? null : title, p.isEmpty() ? null : priority(p),
                    d.isEmpty() || d.equals("-") ? null : date(d), !d.isEmpty());
                out.println("ویرایش موفق");
            }
            case "10" -> {
                long taskId = id("شناسه کار"); todo.getTask(taskId);
                String s = ask("وضعیت (1 انجام‌شده/0 انجام‌نشده)").strip();
                if (!s.equals("0") && !s.equals("1")) throw new RuleViolation("وضعیت نامعتبر است");
                todo.changeStatus(taskId, s.equals("1")); out.println("وضعیت تغییر کرد");
            }
            case "11" -> {
                long taskId = id("شناسه کار"); printTask(todo.getTask(taskId));
                boolean yes = ask("حذف شود؟ (y/N)").strip().equalsIgnoreCase("y");
                out.println(todo.deleteTask(taskId, yes) ? "کار حذف شد" : "حذف لغو شد");
            }
            case "12" -> {
                var tasks = todo.overdue();
                if (tasks.isEmpty()) out.println("کار عقب‌افتاده‌ای وجود ندارد");
                for (var item : tasks) { out.print(item.listName() + " | "); printTask(item.task()); }
            }
            default -> out.println("گزینه نامعتبر");
        }
    }

    private String ask(String prompt) { out.print(prompt + ": "); out.flush(); return input.nextLine(); }
    private long id(String prompt) { return Long.parseLong(ask(prompt).strip()); }
    private Priority priority(String value) {
        return switch (value.strip()) {
            case "1" -> Priority.LOW; case "2" -> Priority.MEDIUM; case "3" -> Priority.HIGH;
            default -> throw new RuleViolation("اولویت نامعتبر است");
        };
    }
    private LocalDate date(String value) {
        String text = value.strip();
        if (text.isEmpty()) return null;
        if (!text.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))
            throw new RuleViolation("تاریخ میلادی معتبر به شکل YYYY-MM-DD وارد کنید");
        return LocalDate.parse(text);
    }
    private void printTask(Task t) {
        String p = switch(t.priority()) { case LOW -> "کم"; case MEDIUM -> "متوسط"; case HIGH -> "زیاد"; };
        out.printf("%d | %s | %s | %s | %s%n", t.id(), t.title(), p,
            t.due() == null ? "بدون مهلت" : t.due(), t.done() ? "انجام‌شده" : "انجام‌نشده");
    }
}
