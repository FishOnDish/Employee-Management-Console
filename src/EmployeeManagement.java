import java.util.*;

import exceptions.InvalidEmployeeException;
import exceptions.InvalidEmployeeException.*;

public class EmployeeManagement {

    private static final Scanner in = new Scanner(System.in); // final to avoid assign another scanner
    private static final EmployeeService service = new EmployeeService();

    //Console - UI
    private static void printMenu(){
        System.out.println("""
                1. Add employee
                2. List employees
                3. Search by ID
                4. Update employee name
                5. Remove employee
                6. Show total payroll
                0. Exit""");
    }

    //Console - Actions
    //Add
    private static void addEmployee() throws InvalidEmployeeException{
        System.out.println("Type: 1) Full-time  2) Part-time  3) Manager");
        System.out.println("Type: ");
        EmployeePosition position = EmployeePosition.choosePos(in.nextInt());

        System.out.println("ID: ");
        int id = in.nextInt();

        in.nextLine(); //Consume the leftover newline

        System.out.println("Name: ");
        String name = in.nextLine();

        Employee e;
        switch (position) {
            case FULL_TIME:
            {
                System.out.println("Monthly salary: ");
                double monthlySalary = in.nextDouble();
                e = new FullTimeEmployee(id, name, monthlySalary);
                break;
            }
            case PART_TIME:
            {
                System.out.println("Hourly rate: ");
                double hourlyRate = in.nextDouble();
                System.out.println("Hours worked: ");
                int hoursWorked = in.nextInt();
                e = new PartTimeEmployee(id, name, hourlyRate, hoursWorked);
                break;
            }
            case MANAGER:
            {
                System.out.println("Monthly salary: ");
                double monthlySalary = in.nextDouble();
                System.out.println("Bonus: ");
                double bonus = in.nextDouble();
                e = new Manager(id, name, monthlySalary, bonus);
                break;
            }
            default:
                throw new InvalidEmployeeException.InvalidInputException("Invalid employee type: " + position);
        }
        service.add(e);
        System.out.println("Employee added.");
    }

    //Display list of employee
    private static void displayEmployees(){
        if(service.DisplayInfo().isEmpty()){
            System.out.println("No employee yet!");
            return;
        }
        service.DisplayInfo().forEach(System.out::println);
    }

    //Search employee
    private static void searchEmployee() throws InvalidEmployeeException{
        System.out.println("ID to search: ");
        int id = in.nextInt();
        Employee e = service.find(id);
        System.out.println(e);
    }

    //Update name
    private static void updateName() throws InvalidEmployeeException{
        System.out.println("ID to update: ");
        int id = in.nextInt();
        Employee e = service.find(id);
        System.out.println(e);

        in.nextLine();

        System.out.println("New name: ");
        String newName = in.nextLine();
        e.setName(newName);
        System.out.println("Name updated!");
    }

    //Remove employee
    private static void removeEmployee()throws InvalidEmployeeException{
        System.out.println("ID to remove: ");
        int id = in.nextInt();
        service.remove(id);
        System.out.println("Employee has been removed!");
    }

    public static void main(String[] args) {

        boolean running = true;

        System.out.println("Hello and welcome!");
        System.out.println("=== EMPLOYEE MANAGEMENT SYSTEM ===");

        while(running){
            printMenu();
            try{
                System.out.println("Choose an option: ");
                int choice = in.nextInt();
                switch (choice){
                    case 1:
                        addEmployee();
                        break;
                    case 2:
                        displayEmployees();
                        break;
                    case 3:
                        searchEmployee();
                        break;
                    case 4:
                        updateName();
                        break;
                    case 5:
                        removeEmployee();
                        break;
                    case 6:
                        System.out.print("Total monthly payroll: " + service.totalPayroll());
                        break;
                    case 0:
                        running = false;
                        break; //Bug: No break fix
                    default:
                        System.out.println("Unknown option. Pick a number from the menu.");
                        break;
                }
            } catch (InvalidEmployeeException e) {
                //Expected errors: show a message and continue
                System.out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e){
                System.out.println("Input closed. Exiting.");
                running = false;
            } catch (Exception e) {
                //Just to be sure in case unexpected thing happen
                System.out.println("Unexpected error: " + e);
            } finally {
                if(running){
                    System.out.println();
                }
            }
        }
        System.out.println("Goodbye!");
    }
}