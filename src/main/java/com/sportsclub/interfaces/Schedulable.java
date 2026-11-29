// 3. Schedulable.java
package com.sportsclub.interfaces;

public interface Schedulable {
    String getDayOfWeek();
    String getStartTime();   // بصيغة "HH:mm" مثل "14:00"
    String getEndTime();     // بصيغة "HH:mm" مثل "16:00"
    String getLocation();
    boolean conflictsWith(Schedulable other);
}