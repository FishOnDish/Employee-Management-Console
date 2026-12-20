import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import exceptions.InvalidEmployeeException;
import exceptions.InvalidEmployeeException.*;

abstract class Employee {
    private final int id;
    private String name;
    private final EmployeePosition position;
    private final LocalDate hireDate;

    protected Employee(int id, String name, EmployeePosition position, LocalDate hireDate) throws InvalidEmployeeException {
        if(id <= 0){
            throw new InvalidEmployeeException.InvalidInputException("ID must be a positive number!");
        }
        this.id = id;
        this.name = name;
        this.position = position;
        this. hireDate = hireDate;
    }

    //Getters
    public int getId() {
        return id;
    }

    //Don't delete, may use in the future
    public String getName() {
        return name;
    }

    public EmployeePosition getPosition(){
        return position;
    }

    public abstract double getSalary();

    public LocalDate getHireDate() {
        return hireDate;
    }

    public Long getYearOfService(){
        return ChronoUnit.YEARS.between(hireDate, LocalDate.now());
    }

    //Setters

    public void setName(String name) throws InvalidEmployeeException{
        if(name == null || name.trim().isEmpty()){
            throw new InvalidEmployeeException.InvalidInputException("Name cannot be empty!");
        }
        this.name = name;
    }

    //Method to convert information to string
    @Override
    public String toString() {
        return String.format("%-6d %-20s %-12s %-12s %,12.2f", id, name, position.getPositionInString(), hireDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), getSalary());
    }

    //CSV: built common column for csv
    public final String toCSV(){
        return String.join(",",
                position.name(), //Get the name of the enum and convert it to string
                String.valueOf(id),
                EmployeeCSV.escape(name),
                hireDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                csvExtraColumn()
                );
    }

    //Abstract to include extra column from each position
    protected abstract String csvExtraColumn();
}

class FullTimeEmployee extends Employee{
    private double monthlySalary;

    //A protected constructor so that the manager can pass its own position up
    protected FullTimeEmployee(int id, String name, double monthlySalary, LocalDate hireDate) throws InvalidEmployeeException{
        this(id, name, monthlySalary, EmployeePosition.FULL_TIME, hireDate);
    }

    public FullTimeEmployee(int id, String name, double monthlySalary, EmployeePosition position, LocalDate hireDate) throws InvalidEmployeeException{
        super(id, name, position, hireDate);
        setMonthlySalary(monthlySalary);
    }

    //Getters

    @Override
    public double getSalary() {
        return monthlySalary;
    }

    public double getMonthlySalary(){
        return monthlySalary;
    }

    //Setters

    public void setMonthlySalary(double monthlySalary) throws InvalidEmployeeException {
        if(monthlySalary < 0){
            throw  new InvalidEmployeeException.InvalidInputException("Salary cannot be negative!");
        }
        this.monthlySalary = monthlySalary;
    }

    @Override
    protected String csvExtraColumn() {
        return monthlySalary + ",,,";
    }
}

class PartTimeEmployee extends Employee{
    private double hourlyRate;
    private double hoursWorked;

    public PartTimeEmployee(int id, String name, double hourlyRate, double hoursWorked, LocalDate hireDate) throws InvalidEmployeeException{
        super(id, name, EmployeePosition.PART_TIME, hireDate);
        setHourlyRate(hourlyRate);
        setHoursWorked(hoursWorked);
    }

    //Add a function to compute monthly salary and get position

    @Override
    public double getSalary() {
        return hourlyRate * hoursWorked;
    }

    public double getHourlyRate(){
        return hourlyRate;
    }

    public double getHoursWorked() {
        return hoursWorked;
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

    @Override
    protected String csvExtraColumn() {
        return "," + hourlyRate + "," + hoursWorked + ",";
    }
}

class Manager extends FullTimeEmployee{
    private double bonus;

    public Manager(int id, String name, double monthlySalary, double bonus, LocalDate hireDate) throws InvalidEmployeeException{
        super(id, name, monthlySalary, EmployeePosition.MANAGER, hireDate);
        setBonus(bonus);
    }

    //Add a function to compute monthly salary and get position

    @Override
    public double getSalary() {
        return super.getSalary() + bonus;
    }

    public double getBonus() {
        return bonus;
    }
    //super class Full time employee already have a getter for monthly salary

    // Setter for bonus

    public void setBonus(double bonus) throws InvalidEmployeeException {
        if(bonus < 0){
            throw new InvalidEmployeeException.InvalidInputException("Bonus cannot be negative!");
        }
        this.bonus = bonus;
    }

    // MUST override: otherwise a manager is exported as full-time and the bonus is lost
    @Override
    protected String csvExtraColumn() {
        return getMonthlySalary() + ",,," + bonus;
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
        return employees.values().stream().mapToDouble(Employee::getSalary).sum();
    }

    // Group by position using Map<key, List>
    public Map<EmployeePosition, List<Employee>> groupByPosition(){
        return employees.values().stream().collect(
                Collectors.groupingBy(
                    Employee::getPosition,
                    ()->new EnumMap<>(EmployeePosition.class),
                    Collectors.toList())
        );
    }

    public List<Employee> sortedBySalary(){

        //Collections.sort(sortedList,Comparator.comparingDouble(Employee::getSalary).reversed());
        return employees.values().stream().sorted(
                Comparator.comparingDouble(Employee::getSalary).reversed()
        ).toList();

    }

    // Show unique name
    public Set<String> uniqueName(){
//        Set<String> uniqueSetName = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
//        // CASE_INSENSITIVE_ORDER can be used for case-insensitive sorting
//
//        for(Employee e: employees.values()){
//            uniqueSetName.add(e.getName());
//        }
//
//        return uniqueSetName;

        return employees.values().stream().map(Employee::getName)
                .collect(
                        Collectors.toCollection(() -> new TreeSet<>(String.CASE_INSENSITIVE_ORDER)
                )
        );
    }

    //Dequeue can be added and remove from both side, faster than linked list, unlimited size
    private final Queue<Integer> payQueue = new ArrayDeque<>();

    public void queueForPayment(int id) throws InvalidEmployeeException{
        find(id);
        if(payQueue.contains(id)){
            throw new InvalidInputException("ID " + id + " is already in queue!");
        }
        payQueue.offer(id);
    }

    public Employee payNext() throws InvalidEmployeeException {
        Integer id = payQueue.poll(); // null if empty
        if (id == null) {
            throw new InvalidEmployeeException.EmptyQueueException(); // unchecked
        }
        return find(id);
    }

    public List<Employee> hiredAfter (LocalDate hiredDate){
        return employees.values().stream().filter(e -> e.getHireDate().isAfter(hiredDate))
                .toList();
    }

    public List<Employee> sortedByWorkedYears(){
        return employees.values().stream().sorted(Comparator.comparing(Employee::getYearOfService).reversed()).toList();
    }
}