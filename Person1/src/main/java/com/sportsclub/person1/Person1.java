/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.sportsclub.person1;

/**
 *
 * @author anton
 */
public abstract class Person1 {

    private int id;
    private String name;
    private String email;
    private String phone;
    
    
    public void setId(int id) throws InvalidInputException {
        if (id <= 0) {
            throw new InvalidInputException("ID must be greater than 0.");
        }
        this.id = id;
    }
    
    public void setName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Name cannot be empty.");
        }
        this.name = name.trim();
    }
    
    public void setEmail(String email) throws InvalidInputException {
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new InvalidInputException("Email must contain '@'.");
        }
        this.email = email.trim();
    }
    
    public void setPhone(String phone) throws InvalidInputException {
        if (phone == null) {
            throw new InvalidInputException("Phone cannot be null.");
        }
        this.phone = phone.trim();
    }
    
    public Person1(int id, String name, String email, String phone) throws InvalidInputException {
        setId(id);
        setName(name);
        setEmail(email);
        setPhone(phone);
    }
    
    public abstract String getRole();
    public abstract String getSummary();

    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }
    public String getPhone() {
        return phone;
    }
    
    @Override
    public String toString() {
        return getSummary();
    }
}
