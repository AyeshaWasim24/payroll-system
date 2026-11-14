package model;

public abstract class Employee {
    private int id;
    private String name;
 
    public Employee(int id, String name){
       setId(id);
       setName(name);
    }
 
    public int getId() { return id; }
    public void setId(int id) { 
    if(id<=0){
        throw new IllegalArgumentException("Id cannot be zero or negative!");
        }
    this.id = id; 
}
 
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("This field cannot be empty!");
        }
        this.name = name.trim(); 
    }

    public abstract double calculatePay();
    public abstract String getType();
}   
    

