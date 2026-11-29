package model;

public class User {
  private String userName;
  private String passWord;
  private String role;
  private int employeeId;
  
  public User(String username, String password, String role, int employeeId) {
    setUsername(username);
    setPassword(password);
    setRole(role);
    this.employeeId = employeeId;
    }
  
  public String getUsername(){ return userName;}
  public String getRole(){return role;}
  public String getPassword() { return passWord; }
  public int getEmployeeId(){return employeeId;}
  public boolean checkPassword(String input) {
        return passWord.equals(input);
    }
  public void setUsername(String userName){
          if (userName == null || userName.trim().isEmpty()) {
            throw new IllegalArgumentException("This field cannot be empty!");
        }
        this.userName = userName.trim(); 
  }
  public void setRole(String role){
    if (!role.equals("ADMIN") && !role.equals("EMPLOYEE")) {
        throw new IllegalArgumentException("Role must be ADMIN or EMPLOYEE!");
    }
    this.role = role;
  }
   public void setPassword(String passWord){
          if (passWord == null || passWord.trim().isEmpty()) {
            throw new IllegalArgumentException("This field cannot be empty!");
        }
        this.passWord = passWord.trim(); 
  }
}
