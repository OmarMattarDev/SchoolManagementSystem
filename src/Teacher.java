import java.util.*;
public class Teacher extends Person{

    private double salary;

    private String subject;

    private final Set<String> classes;

    public Teacher(
            int id,
            String name,
            int age,
            PersonStatus status,
            double salary,
            String subject
    )
    {
        super(id, name, age, status);
        setSalary(salary);
        setSubject(subject);
        classes=new HashSet<>();
    }

    public double getSalary() {
        return salary;
    }

    public String getSubject() {
        return subject;
    }

    public Set<String> getClasses() {
        return new HashSet<>(classes);
    }

    @Override
    protected void setId(int id) {
        if(id<1000||id>9999){
            throw new IllegalArgumentException("Teacher ID must be between 1000 and 9999");
        }
        super.setId(id);
    }

    @Override
    protected void setAge(int age) {
        if(age<24||age>65){
            throw new IllegalArgumentException("Teacher age must be between 24 and 65");
        }
        super.setAge(age);
    }

    private void setSalary(double salary) {
        if(salary<=0.0){
            throw new IllegalArgumentException("Salary must be greater than 0.0");
        }
        this.salary = salary;
    }

    private void setSubject(String subject) {
        if(subject == null || subject.isBlank()){
            throw new IllegalArgumentException("Subject cannot be null or blank");
        }
        this.subject = subject.trim().toUpperCase(Locale.ROOT);
    }

    public void increaseSalary(double salary){
        if(salary<=0.0){
            throw new IllegalArgumentException("Salary must be greater than 0.0");
        }
        setSalary(this.salary+salary);
    }

    public void decreaseSalary(double salary){
        if(salary<=0.0){
            throw new IllegalArgumentException("Salary must be greater than 0.0");
        }
        if(salary>=this.salary){
            throw new IllegalArgumentException("Salary must be less than current salary");
        }
        setSalary(this.salary-salary);
    }

    public void assignClass(String className){
        if(className == null || className.isBlank()){
            throw new IllegalArgumentException("Class cannot be null or blank");
        }
        String trimmedUpperClass=className.trim().toUpperCase(Locale.ROOT);
        classes.add(trimmedUpperClass);
    }

    public boolean removeClass(String className){
        if(className == null || className.isBlank()){
            throw new IllegalArgumentException("Class cannot be null or blank");
        }
        String trimmedUpperClass=className.trim().toUpperCase(Locale.ROOT);
        return classes.remove(trimmedUpperClass);
    }


    @Override
    public String toString() {
        return new StringBuilder(super.toString())
                .append("Salary : ").append(salary)
                .append("\nSubject : ").append(subject)
                .append("\nClasses : ").append(classes)
                .append("\n")
                .toString();
    }
}