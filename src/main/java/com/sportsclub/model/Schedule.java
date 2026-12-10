/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author lolyb
 */
public class Schedule {
    public String trainer;
    public String day;
    public int time;
    public String court;
    public List <Schedule> mySchedule;
    public Schedule(String trainer,String day,int time,String court){
        this.trainer = trainer;
        this.day = day;
        this.time = time;
        this.court = court;
        
    }
    public void addTraining(Schedule s)throws ScheduleConflictException {
        for(int i = 0; i<mySchedule.size() ;i++){
        if(mySchedule.get(i).day == s.day && mySchedule.get(i).time == s.time) throw new ScheduleConflictException("you already have a training in this time");
        }    
        this.mySchedule.add(s);
        
      
    }
    
    public void showMySchedule(){
        for(int i = 0; i<mySchedule.size() ;i++){
            System.out.println("The trainer: " + mySchedule.get(i).trainer + "The day: " + mySchedule.get(i).day + "The time: "+ mySchedule.get(i).time + "The court: " + mySchedule.get(i).court );
            
        }
    }
    
    
}


