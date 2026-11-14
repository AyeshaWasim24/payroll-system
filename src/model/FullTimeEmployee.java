package model;

public class FullTimeEmployee extends Employee {
    private double baseSalary;
    private double bonus;
 
    public FullTimeEmployee(int id, String name, double baseSalary, double bonus) {
        super(id, name);
        setBaseSalary(baseSalary);
        setBonus(bonus);
    }
    public double getBaseSalary() { return baseSalary; }
    public void setBaseSalary(double baseSalary) {  
        if (baseSalary <= 0) {
            throw new IllegalArgumentException("Base Salary cannot be zero or negative!");
        }
        this.baseSalary = baseSalary;  
    }
    public double getBonus() { return bonus; }
    public void setBonus(double bonus) {
                        if(bonus<0){
        throw new IllegalArgumentException("Bonus cannot be negative!");
        }
        this.bonus = bonus; 
    }
 
    @Override
    public double calculatePay() {
        return getBaseSalary() + bonus;
    }
 
    @Override
    public String getType() {
        return "Full-Time";
    }
}
