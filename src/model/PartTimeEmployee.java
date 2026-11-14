package model;

public class PartTimeEmployee extends Employee {
    private double hoursWorked;
    private double hourlyRate;
 
    public PartTimeEmployee(int id, String name,double hoursWorked, double hourlyRate) {
        super(id, name);
        setHoursWorked(hoursWorked);
        setHourlyRate(hourlyRate);
    }
 
    public double getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(double hoursWorked) { 
                if(hoursWorked<=0){
        throw new IllegalArgumentException("Hours worked cannot be zero or negative!");
        }
        this.hoursWorked = hoursWorked;
    }
 
    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { 
                if(hourlyRate<=0){
        throw new IllegalArgumentException("Hourly rate cannot be zero or negative!");
        }
        this.hourlyRate = hourlyRate; 
    }
 
    @Override
    public double calculatePay() {
        return hoursWorked * hourlyRate;
    }
 
    @Override
    public String getType() {
        return "Part-Time";
    }
}
