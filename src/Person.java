public abstract class Person {

    private String name;

    private int age,id;

    private PersonStatus status;

    public Person(
            int id,
            String name,
            int age,
            PersonStatus status
    )
    {
        setId(id);
        setName(name);
        setAge(age);
        setStatus(status);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public PersonStatus getStatus() {
        return status;
    }

    protected void setName(String name) {
        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        String trimmedName=name.trim();
        if(trimmedName.length()<3){
            throw new IllegalArgumentException("Name must be at least 3 characters");
        }
        this.name = trimmedName;
    }

    protected void setAge(int age) {
        if(age<17||age>65){
            throw new IllegalArgumentException("Age must be between 17 and 65");
        }
        this.age=age;
    }

    protected void setId(int id) {
        if(id<1000){
            throw new IllegalArgumentException("ID cannot be less than 1000");
        }
        this.id = id;
    }

    protected void setStatus(PersonStatus status) {
        if(status==null){
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = status;
    }

    public void changeStatus(PersonStatus status){
        setStatus(status);
    }

    public void increaseAge(){
        setAge(age+1);
    }

    @Override
    public String toString() {
        return new StringBuilder()
                .append("\nId : ").append(id)
                .append("\nName : ").append(name)
                .append("\nAge : ").append(age)
                .append("\nStatus : ").append(status)
                .append("\n")
                .toString();
    }
}