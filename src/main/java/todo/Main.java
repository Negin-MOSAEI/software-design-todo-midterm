package todo;

import java.time.Clock;
import java.util.Scanner;
import todo.cli.ConsoleUI;
import todo.repository.*;
import todo.service.*;

public final class Main {
    public static void main(String[] args) {
        Session session = new Session();
        AuthService auth = new AuthService(new AccountStore(), session, new PasswordHasher());
        TodoService todo = new TodoService(new ListStore(), new TaskStore(), session, Clock.systemDefaultZone());
        new ConsoleUI(auth, todo, new Scanner(System.in, "UTF-8"), System.out).run();
    }
}
