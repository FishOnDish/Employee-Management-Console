package exceptions;

public class InvalidEmployeeException extends Exception{
    public InvalidEmployeeException(String message){
        super (message);
    }

    public static class InvalidInputException extends InvalidEmployeeException{
        public InvalidInputException(String message){
            super(message);
        }
    }

    public static class DuplicateEmployeeException extends InvalidEmployeeException{
        public DuplicateEmployeeException(int id){
            super("An employee with this ID (" + id + ") already exists!");
        }
    }

    public static class EmployeeNotFoundException extends InvalidEmployeeException{
        public EmployeeNotFoundException(int id){
            super("No employee found with ID: " + id + "!");
        }
    }

    public static class EmptyQueueException extends RuntimeException {
        public EmptyQueueException() {
            super("The payment queue is empty!");
        }
    }
}
