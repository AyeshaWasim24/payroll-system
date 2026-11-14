package model;

public class Manager extends FullTimeEmployee {
    private double allowance;
 
    public Manager(int id, String name, double baseSalary, double bonus, double allowance) {
        super(id, name, baseSalary, bonus);
        setAllowance(allowance);
    }
 
    public double getAllowance() { return allowance; }
    public void setAllowance(double allowance) { 
                        if(allowance<0){
        throw new IllegalArgumentException("Allowance cannot be negative!");
        }
    this.allowance = allowance; 
    }
 
    @Override
    public double calculatePay() {
        return super.calculatePay() + allowance;
    }
 
    @Override
    public String getType() {
        return "Manager";
    }
}