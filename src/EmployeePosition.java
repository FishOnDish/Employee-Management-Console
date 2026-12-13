import exceptions.InvalidEmployeeException;

public enum EmployeePosition {
    FULL_TIME("Full-Time"),
    PART_TIME("Part-Time"),
    MANAGER("Manager");

    private final String position;

    EmployeePosition(String position){
        this.position = position;
    }

    //Getter

    public String getPositionInString() {
        return position;
    }

    // Method to select position
    public static EmployeePosition choosePos(int choice) throws InvalidEmployeeException{
        return switch (choice) {
            case 1 -> FULL_TIME;
            case 2 -> PART_TIME;
            case 3 -> MANAGER;
            default -> throw new InvalidEmployeeException.InvalidInputException("Invalid employee type: " + choice);
        };
    }

    @Override
    public String toString() {
        return position;
    }
}
