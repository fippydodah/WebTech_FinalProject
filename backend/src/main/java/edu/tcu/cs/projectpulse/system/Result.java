package edu.tcu.cs.projectpulse.system;

public record Result(boolean flag, int code, String message, Object data) {
    public static Result ok(String message, Object data) {
        return new Result(true, 200, message, data);
    }
    public static Result ok(String message) {
        return new Result(true, 200, message, null);
    }
    public static Result fail(int code, String message) {
        return new Result(false, code, message, null);
    }
}
