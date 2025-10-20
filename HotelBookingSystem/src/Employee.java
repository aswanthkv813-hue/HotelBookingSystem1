public class Employee {
    private int id;
    private String name;
    private String position;
    private String email;
    private String phone;

    public Employee(int id, String name, String position, String email, String phone) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.email = email;
        this.phone = phone;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPosition() { return position; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}
