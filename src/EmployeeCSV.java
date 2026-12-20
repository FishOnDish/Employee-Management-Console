import exceptions.InvalidEmployeeException;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class EmployeeCSV {
    //CSV header
    private static final String HEADER = "position,id,name,hireDate,monthlySalary,hourlyRate,hoursWorked,bonus";

    //Export: each employee write its own line
    static void exportCSV(Collection<Employee> employees, Path file) throws IOException{
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        employees.stream().map(Employee::toCSV).forEach(lines::add);
        Files.write(file, lines);
    }

    // Parsing data to be sure
    // Parsing can't be polymorphic (there is no object yet), so it stays a switch
    private static Employee parse(String line) throws InvalidEmployeeException {
        // Split on commas outside quotes; -1 keeps trailing empty cells
        String[] p = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        if (p.length != 8) {
            throw new IllegalArgumentException("expected 8 columns but found " + p.length);
        }

        EmployeePosition position = EmployeePosition.valueOf(p[0].trim());
        int id = Integer.parseInt(p[1].trim());
        String name = unescape(p[2]);
        LocalDate hireDate = LocalDate.parse(p[3].trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        return switch (position) {
            case FULL_TIME -> new FullTimeEmployee(id, name,
                    Double.parseDouble(p[4].trim()), hireDate);
            case PART_TIME -> new PartTimeEmployee(id, name,
                    Double.parseDouble(p[5].trim()), Double.parseDouble(p[6].trim()), hireDate);
            case MANAGER -> new Manager(id, name,
                    Double.parseDouble(p[4].trim()), Double.parseDouble(p[7].trim()), hireDate);
        };
    }

    //Import: returns error message per bad line
    static List<String> importCSV(Path file, EmployeeService service) throws  IOException{
        List<String> errors = new ArrayList<>();
        List<String> lines = Files.readAllLines(file);

        for(int i = 1; i < lines.size(); i++){ // i = 1 Skips the header
            String line = lines.get(i);
            if(line.isBlank()){
                continue;
            }
            try{
                service.add(parse(line));
            } catch (InvalidEmployeeException | DateTimeParseException | IllegalArgumentException ex){
                errors.add("Line " + (i + 1) + ": " + ex.getMessage());
            }
        }
        return errors;
    }

    // In case name contain comma or quotes
    static String escape(String s) {
        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String unescape(String s) {
        s = s.trim();
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }
}
