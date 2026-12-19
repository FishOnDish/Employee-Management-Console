import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

import exceptions.InvalidEmployeeException;
import exceptions.InvalidEmployeeException.*;

public class EmployeeManagement {

    private static final Scanner in = new Scanner(System.in); // final to avoid assign another scanner
    private static final EmployeeService service = new EmployeeService();

    //Console - UI
    //Main menu
    private static void printMenu(){
        System.out.println("""
                1. Add employee
                2. List employees
                3. Search by ID
                4. Update employee
                5. Remove employee
                6. Show total payroll
                7. Employee list group by position
                8. Employee list sorted by salary
                9. List of unique employee name
                10. Add employee to pay queue
                11. Paid user from pay queue (employee in queue will be paid in order)
                12. List of employee hired after date
                13. Employee list sorted by working year
                14. Export Employee list to a .CSV file
                15. Import Employee list from a .CSV file
                0. Exit""");
    }

    //Update menu
    private static void printUpdateMenu(){
        System.out.println("""
                1. Update name
                2. Update Salary
                0. Return""");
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

        System.out.println("Hire date (dd/MM/yyyy) leave this blank if the hire date is today: ");
        String Date = in.nextLine();
        LocalDate hireDate;
        if(Date.isBlank()){
            hireDate = LocalDate.now();
        }else{
            hireDate = LocalDate.parse(Date, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }

        Employee e;
        switch (position) {
            case FULL_TIME:
            {
                System.out.println("Monthly salary: ");
                double monthlySalary = in.nextDouble();
                e = new FullTimeEmployee(id, name, monthlySalary, hireDate);
                break;
            }
            case PART_TIME:
            {
                System.out.println("Hourly rate: ");
                double hourlyRate = in.nextDouble();
                System.out.println("Hours worked: ");
                int hoursWorked = in.nextInt();
                e = new PartTimeEmployee(id, name, hourlyRate, hoursWorked, hireDate);
                break;
            }
            case MANAGER:
            {
                System.out.println("Monthly salary: ");
                double monthlySalary = in.nextDouble();
                System.out.println("Bonus: ");
                double bonus = in.nextDouble();
                e = new Manager(id, name, monthlySalary, bonus, hireDate);
                break;
            }
            default:
                throw new InvalidEmployeeException.InvalidInputException("Invalid employee type: " + position);
        }
        service.add(e);
        //System.out.println(service.DisplayInfo());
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

    //Update employee
    private static void updateEmployee() throws InvalidEmployeeException{
        System.out.println("ID to update: ");
        int id = in.nextInt();
        Employee e = service.find(id);
        System.out.println(e);

        printUpdateMenu();
        in.nextLine();
        int choice = in.nextInt();
        switch (choice) {
            case 1:
                System.out.println("New name: ");
                in.nextLine();
                String newName = in.nextLine();
                e.setName(newName);
                System.out.println("Name updated!");
                break;
            case 2:
                System.out.println("New salary");
                switch(e.getPosition()){
                    case FULL_TIME:
                        FullTimeEmployee newFullTimeE = (FullTimeEmployee) e;
                        System.out.println("New monthly salary: ");
                        double newMonthlySalary = in.nextDouble();
                        newFullTimeE.setMonthlySalary(newMonthlySalary);
                        break;
                    case PART_TIME:
                        PartTimeEmployee newPartTimeE = (PartTimeEmployee) e;
                        System.out.println("New hourly rate: ");
                        double newRate = in.nextDouble();
                        System.out.println("New hours worked: ");
                        double newHours = in.nextDouble();
                        newPartTimeE.setHourlyRate(newRate);
                        newPartTimeE.setHoursWorked(newHours);
                        break;
                    case MANAGER:
                        Manager newManager = (Manager) e;
                        System.out.println("New monthly salary: ");
                        double newMaSalary = in.nextDouble();
                        System.out.println("New bonus: ");
                        double newBonus = in.nextDouble();
                        newManager.setMonthlySalary(newMaSalary);
                        newManager.setBonus(newBonus);
                        break;
                }
                System.out.println("Salary updated: " + e);
                break;
            case 0:
                System.out.println("Return to main menu");
                break;
            default:
                System.out.println("Unknown option. Pick a number from the menu.");
        }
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
                        updateEmployee();
                        break;
                    case 5:
                        removeEmployee();
                        break;
                    case 6:
                        System.out.print("Total monthly payroll: " + service.totalPayroll());
                        break;
                    case 7:
                        System.out.print("Employee list group by position: ");
                        service.groupByPosition().forEach((position, employeesList) -> {
                            System.out.println("== " + position + " (" + employeesList.size() + ")");
                            employeesList.forEach(System.out::println);
                        });
                        break;
                    case 8:
                        System.out.print("Employee list sorted by salary: ");
                        service.sortedBySalary().forEach(System.out::println);
                        break;
                    case 9:
                        System.out.print("List of unique employee name: ");
                        System.out.println(service.uniqueName());
                        break;
                    case 10:
                        System.out.println("ID to queue: ");
                        service.queueForPayment(in.nextInt());
                        System.out.println("Queued.");
                        break;
                    case 11:
                        System.out.println("Paid: " + service.payNext());
                        break;
                    case 12:
                        System.out.println("Hired after (dd/MM/yyyy): ");
                        in.nextLine();
                        service.hiredAfter(LocalDate.parse(in.nextLine(), DateTimeFormatter.ofPattern("dd/MM/yyyy"))).forEach(System.out::println);
                        break;
                    case 13:
                        service.sortedByWorkedYears().forEach(System.out::println);
                        break;
                    case 14: {
                        System.out.println("Export to file (e.g. employees.csv): ");
                        in.nextLine(); // consume leftover newline from the menu choice
                        Path out = Path.of(in.nextLine());
                        EmployeeCSV.exportCSV(service.DisplayInfo(), out);
                        System.out.println("Exported " + service.DisplayInfo().size() + " employees.");
                        break;
                    }
                    case 15: {
                        System.out.println("Import from file: ");
                        in.nextLine();
                        Path src = Path.of(in.nextLine());
                        List<String> errors = EmployeeCSV.importCSV(src, service);
                        System.out.println("Import finished. " + errors.size() + " line(s) skipped.");
                        errors.forEach(System.out::println);
                        break;
                    }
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
            } catch (EmptyQueueException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (InputMismatchException e) {
                System.out.println("Error: please enter a valid number.");
                in.nextLine(); // discard the bad input
            } catch (NoSuchElementException e){
                System.out.println("Input closed. Exiting.");
                running = false;
            } catch (DateTimeParseException e) {
                System.out.println("Error: date must be in dd-MM-yyyy format (e.g. 15-03-2004).");
            }catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            }catch (Exception e) {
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