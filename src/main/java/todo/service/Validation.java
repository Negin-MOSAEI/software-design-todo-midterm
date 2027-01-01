package todo.service;

import todo.model.*;
import java.time.*;

final class Validation {
    private final Clock clock;
    Validation(Clock clock) { this.clock = clock; }

    static String normalize(String value, int max, String label) {
        String result = value == null ? "" : value.strip();
        if (result.isEmpty() || result.codePointCount(0, result.length()) > max)
            throw new RuleViolation(label + " باید بین ۱ تا " + max + " نویسه باشد");
        return result;
    }
    void dueDate(LocalDate due) {
        if (due != null && due.isBefore(LocalDate.now(clock)))
            throw new RuleViolation("مهلت نباید قبل از امروز باشد");
    }
    TaskDraft draft(TaskDraft draft) {
        if (draft == null) throw new RuleViolation("اطلاعات کار الزامی است");
        String name = normalize(draft.title(), 80, "عنوان");
        if (draft.priority() == null) throw new RuleViolation("اولویت نامعتبر است");
        dueDate(draft.due());
        return new TaskDraft(name, draft.priority(), draft.due());
    }
}
