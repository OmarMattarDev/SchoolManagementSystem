import java.util.*;
public class Student extends Person{

    private double gpa;

    private int level;

    private final Set<String> courses;

    public Student(
            int id,
            String name,
            int age,
            PersonStatus status,
            double gpa,
            int level
    )
    {
        super(id, name, age, status);
        setGpa(gpa);
        setLevel(level);
        courses=new HashSet<>();
    }

    public double getGpa() {
        return gpa;
    }

    public int getLevel() {
        return level;
    }

    public Set<String> getCourses() {
        return new HashSet<>(courses);
    }

    @Override
    protected void setId(int id) {
        if(id<10000){
            throw new IllegalArgumentException("Student ID cannot be less than 10000");
        }
        super.setId(id);
    }

    @Override
    protected void setAge(int age) {
        if(age<17||age>30){
            throw new IllegalArgumentException("Student age must be between 17 and 30");
        }
        super.setAge(age);
    }

    private void setGpa(double gpa) {
        if(gpa<0.0||gpa>4.0){
            throw new IllegalArgumentException("GPA must be between 0.0 and 4.0");
        }
        this.gpa = gpa;
    }

    private void setLevel(int level) {
        if(level<1||level>4){
            throw new IllegalArgumentException("Level must be between 1 and 4");
        }
        this.level = level;
    }

    public void changeGPA(double gpa){
        setGpa(gpa);
    }

    public void increaseLevel(){
        setLevel(level+1);
    }

    public void addCourse(String course){
        if(course == null || course.isBlank()){
            throw new IllegalArgumentException("Course cannot be null or blank");
        }
        String trimmedUpperCourse=course.trim().toUpperCase(Locale.ROOT);
        courses.add(trimmedUpperCourse);
    }

    public boolean removeCourse(String course){
        if (course == null || course.isBlank()) {
            throw new IllegalArgumentException("Course cannot be null or blank");
        }
        String trimmedUpperCourse=course.trim().toUpperCase(Locale.ROOT);
        return courses.remove(trimmedUpperCourse);
    }


    @Override
    public String toString() {
        return new StringBuilder(super.toString())
                .append("GPA : ").append(gpa)
                .append("\nLevel : ").append(level)
                .append("\nCourses : ").append(courses)
                .append("\n")
                .toString();
    }
}