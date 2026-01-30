package models;

public class User {
    private int id;
    private String name;
    private String phone;
    private String email;

    public User(int id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public User(String name, String phone, String email) {
        this(0, name, phone, email);
    }

    public int getId()      { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public String getPhone(){ return phone; }
    public String getEmail(){ return email; }

    @Override
    public String toString() {
        return String.format("User #%d | %s | %s | %s",
                id, name, phone, email != null ? email : "-");
    }
}