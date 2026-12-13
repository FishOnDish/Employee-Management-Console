import java.util.*;

import exceptions.InvalidEmployeeException;
import exceptions.InvalidEmployeeException.*;

abstract class Employee {
    private final int id;
    private String name;
    private final EmployeePosition position;

    protected Employee(int id, String name, EmployeePosition position) throws InvalidEmployeeException {
        if(id <= 0){
            throw new InvalidEmployeeException.InvalidInputException("ID must be a positive number!");
        }
        this.id = id;
        this.name = name;
        this.position = position;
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

    //Setters

    public void setName(String name) throws InvalidEmployeeException{
        if(name == null || name.trim().isEmpty()){
            throw new InvalidEmployeeException.InvalidInputException("Name cannot be empty!");
        }
        this.name = name;
    }

    @Override
    public String toString() {
        return String.format("%-6d %-20s %-12s %,12.2f", id, name, position.getPositionInString(), getSalary());
    }

}

class FullTimeEmployee extends Employee{
    private double monthlySalary;

    //A protected constructor so that the manager can pass its own position up
    protected FullTimeEmployee(int id, String name, double monthlySalary) throws InvalidEmployeeException{
        this(id, name, monthlySalary, EmployeePosition.FULL_TIME);
    }

    public FullTimeEmployee(int id, String name, double monthlySalary, EmployeePosition position) throws InvalidEmployeeException{
        super(id, name, position);
        setMonthlySalary(monthlySalary);
    }

    //Getters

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
        super(id, name, EmployeePosition.PART_TIME);
        setHourlyRate(hourlyRate);
        setHoursWorked(hoursWorked);
    }

    //Add a function to compute monthly salary and get position

    @Override
    public double getSalary() {
        return hourlyRate * hoursWorked;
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
        super(id, name, monthlySalary, EmployeePosition.MANAGER);
        setBonus(bonus);
    }

    //Add a function to compute monthly salary and get position

    @Override
    public double getSalary() {
        return super.getSalary() + bonus;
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

    // Group by position using Map<key, List>
    public Map<EmployeePosition, List<Employee>> groupByPosition(){
        Map<EmployeePosition, List<Employee>> groups = new EnumMap<>(EmployeePosition.class);
        for(Employee e : employees.values()){
            EmployeePosition position = e.getPosition();

            // Create an empty list for the first employee in this position
            if(!groups.containsKey(position)){
                groups.put(position, new ArrayList<>());
            }

            //Add the employee to group
            groups.get(position).add(e);
        }

        return groups;
    }

    public List<Employee> sortedBySalary(){
        List<Employee> sortedList = new ArrayList<>(employees.values());

        //Collections.sort(sortedList,Comparator.comparingDouble(Employee::getSalary).reversed());
        sortedList.sort(Comparator.comparingDouble(Employee::getSalary).reversed());

        return sortedList;
    }

    // Show unique name
    public Set<String> uniqueName(){
        Set<String> uniqueSetName = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        // CASE_INSENSITIVE_ORDER can be used for case-insensitive sorting

        for(Employee e: employees.values()){
            uniqueSetName.add(e.getName());
        }

        return uniqueSetName;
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
}