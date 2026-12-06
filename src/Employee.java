import java.util.*;

import exceptions.InvalidEmployeeException;
import exceptions.InvalidEmployeeException.*;

abstract class Employee {
    private final int id;
    private String name;

    protected Employee(int id, String name) throws InvalidEmployeeException {
        if(id <= 0){
            throw new InvalidEmployeeException.InvalidInputException("ID must be a positive number!");
        }
        this.id = id;
        this.name = name;
    }

    //Getters
    public int getId() {
        return id;
    }

    //Don't delete, may use in the future
    public String getName() {
        return name;
    }

    public abstract String getPosition();

    public abstract double getSalary();

    //Setters

    public void setName(String name) throws InvalidEmployeeException{
        if(name == null || name.trim().isEmpty()){
            throw new InvalidEmployeeException.InvalidInputException("Name cannot be empty!");
        }
        this.name = name;
    }

    @Override
    public String toString() {
        return String.format("%-6d %-20s %-12s %,12.2f", id, name, getPosition(), getSalary());
    }

}

class FullTimeEmployee extends Employee{
    private double monthlySalary;

    public FullTimeEmployee(int id, String name, double monthlySalary) throws InvalidEmployeeException{
        super(id, name);
        setMonthlySalary(monthlySalary);
    }

    //Getters

    @Override
    public String getPosition() {
        return "Full-Time";
    }

    @Override
    public double getSalary() {
        return monthlySalary;
    }

    //Setters

    public void setMonthlySalary(double monthlySalary) throws InvalidEmployeeException {
        if(monthlySalary < 0){
            throw  new InvalidEmployeeException.InvalidInputException("Salary cannot be negative!");
        }
        this.monthlySalary = monthlySalary;
    }
}

class PartTimeEmployee extends Employee{
    private double hourlyRate;
    private double hoursWorked;

    public PartTimeEmployee(int id, String name, double hourlyRate, double hoursWorked) throws InvalidEmployeeException{
        super(id, name);
        setHourlyRate(hourlyRate);
        setHoursWorked(hoursWorked);
    }

    //Add a function to compute monthly salary and get position

    @Override
    public double getSalary() {
        return hourlyRate * hoursWorked;
    }

    @Override
    public String getPosition() {
        return "Part-Timer";
    }

    // Setter for hourly rate and hourly worked
    public void setHourlyRate (double hourlyRate) throws InvalidEmployeeException{
        if(hourlyRate < 0){
            throw new InvalidEmployeeException.InvalidInputException("Hourly rate cannot be negative!");
        }
        this.hourlyRate = hourlyRate;
    }

    public void setHoursWorked (double hoursWorked) throws InvalidEmployeeException{
        if(hoursWorked < 0 || hoursWorked > 744){
            throw new InvalidEmployeeException.InvalidInputException("Hours worked must be between 0 and 744!");
        }
        this.hoursWorked = hoursWorked;
    }
}

class Manager extends FullTimeEmployee{
    private double bonus;

    public Manager(int id, String name, double monthlySalary, double bonus) throws InvalidEmployeeException{
        super(id, name, monthlySalary);
        setBonus(bonus);
    }

    //Add a function to compute monthly salary and get position

    @Override
    public double getSalary() {
        return super.getSalary() + bonus;
    }

    @Override
    public String getPosition() {
        return "Manager";
    }

    // Setter for bonus

    public void setBonus(double bonus) throws InvalidEmployeeException {
        if(bonus < 0){
            throw new InvalidEmployeeException.InvalidInputException("Bonus cannot be negative!");
        }
        this.bonus = bonus;
    }
}

class EmployeeService{
    private final Map<Integer, Employee> employees = new TreeMap<>();

    public void add (Employee e) throws InvalidEmployeeException{
        if (employees.containsKey(e.getId())){
            throw new InvalidEmployeeException.DuplicateEmployeeException(e.getId());
        }
        employees.put(e.getId(), e);
    }

    public Employee find(int id) throws InvalidEmployeeException{
        Employee e = employees.get(id);
        if(e == null){
            throw new InvalidEmployeeException.EmployeeNotFoundException(id);
        }
        return e;
    }

    public void remove(int id) throws InvalidEmployeeException{
        if(employees.remove(id) == null){
            throw new InvalidEmployeeException.EmployeeNotFoundException(id);
        }
    }

    public Collection<Employee> DisplayInfo(){
        return employees.values();
    }

    public double totalPayroll(){
        double total = 0;
        for(Employee e : employees.values()){
            total += e.getSalary();
        }
        return total;
    }
}