/**
 * File: UserManager.java
 * Author: Lucas Wu
 * Date: 2025-08-16
 * 
 * Description:
 *  - Loads users from CSV storage at initialization
 *  - Allows registration of new users with unique username check
 *  - Authenticates existing users on login
 *  - Recovers forgotten password via security answer and generates temporart password
 * 
 * Work Log:
 * 2025-08-20 (Lucas Wu):
 * - UserManager.java: Added BookDatabase field and updated constructor to accept BookDatabase dependency
 * - UserManager.java: Modified borrowBook() method to use bookDatabase.borrowBook() instead of direct file operations
 * - UserManager.java: Modified returnBook() method to use bookDatabase.returnBook() instead of direct file operations  
 * - UserManager.java: Modified getBorrowedBooks() method to use bookDatabase.findBookById() instead of FileUtils.loadBooksFromCSV()
 * - UserManager.java: Added validatePassword() method to centralize password complexity validation
 * - UserManager.java: Updated registerUser() method to call validatePassword() for password checking
 * - Main.java: Modified initializeSystem() method to pass bookDatabase to UserManager constructor
 * - Main.java: Simplified registerUser() method by removing duplicate password validation logic
    
 *  2025-08-20 (Thakshanyaa J)
 *      - Moved password verification here to ensure code organization
 * 
 *  2025-08-20 （Lucas Wu）:
 *      - New getAllUsers() methods
 * 
 *  2025-08-19 (Harun Latif):
 *      Add returnBook in User manager
 *      Add View Borrowed books in User manager
 *      Moved user information here to work with the csv file
 *      Reworked the borrow function to work with return
 *      
 * 
 *  2025-08-19 （Lucas Wu）:
 *    - New: Verify password length on registerUser()
 * 
 *  2025-08-18 (Lucas Wu):
 *    Added JavaDoc across method
 * 
 *  2025-08-16 (Lucas Wu):
 *   Implementation of core function 
 */

package service;

import java.util.ArrayList;
import java.util.Random;
import java.io.FileWriter; // no more using
import java.io.PrintWriter;
import java.io.IOException;
import java.util.stream.Collectors;

import model.Book;
import model.User;
import util.FileUtils;


public class UserManager 
{
    private ArrayList<User> userList; // List of all users
    private BookDatabase bookDatabase; // Reference to BookDatabase for borrowing/returning books

    
    /**
     * Constructs the UserManager and loads existing users
     * @return - List of all users
     */
    public ArrayList<User> getAllUsers() 
    {
        return new ArrayList<>(userList);
    }


    /**
     * Constructs the UserManager with BookDatabase dependency
     */
    public UserManager(BookDatabase bookDatabase) 
    {
        this.bookDatabase = bookDatabase;
        userList = FileUtils.loadUsersFromCSV();
        System.out.println("Loaded " + userList.size() + " users");
    }
    
    /**
     * Deletes a user
     * @param deleteUser removes a user
    **/
    public void deleteUser(String username)
    {
        for (int i = 0; i < userList.size(); i++)
        {
            if (userList.get(i).getStrUsername().equals(username))
            {
                userList.remove(i);
                break;
            }
        }
        //update list to csv
        saveUsersToCsv("users.csv");
    }
    
    
    /**
     * Borrows a book for a user using the BookDatabase
     * @param strUsername - the username borrowing the book
     * @param strBookId - the book ID to borrow
     * @return - true if borrow succeeded; false otherwise
     */
    public boolean borrowBook(String strUsername, String strBookId) 
    {
        User user = findUserByUsername(strUsername); // Find user
        if (user == null) 
        {
            return false;
        }
        
        // Use BookDatabase to handle borrowing
        boolean success = bookDatabase.borrowBook(strBookId); // Borrow book from database
        if (success) 
        {
            user.getBorrowedBookIds().add(strBookId); // Add book to user's borrowed list
            FileUtils.saveUsersToCSV(userList); // Save updated user list
            return true;
        }
        
        return false;
    }
    
    
    /**
     * Returns a borrowed book for a user using the BookDatabase
     * @param strUsername - the username returning the book
     * @param strBookId - the book ID to return
     * @return - true if return succeeded; false otherwise
     */
    public boolean returnBook(String strUsername, String strBookId) 
    {
        User user = findUserByUsername(strUsername);
        if (user == null || !user.getBorrowedBookIds().contains(strBookId)) 
        {
            return false;
        }
        
        // Use BookDatabase to handle returning
        bookDatabase.returnBook(strBookId);
        user.getBorrowedBookIds().remove(strBookId);
        FileUtils.saveUsersToCSV(userList);
        return true;
    }
    
    
    /**
     * Gets a list of books borrowed by a user
     * @param strUsername - the username to check
     * @return - ArrayList<String> of borrowed book IDs
     */
    public ArrayList<String> getBorrowedBookIds(String strUsername)
    {
        User user = findUserByUsername(strUsername);
        if(user != null)
        {
            return user.getBorrowedBookIds();
        }
        return new ArrayList<>();
    }
    

    /**
     * Gets borrowed books using BookDatabase instead of direct file access
     * @param strUsername - the username to check
     * @return - ArrayList<Book> of borrowed books
     */
    public ArrayList<Book> getBorrowedBooks(String strUsername) 
    {
        User user = findUserByUsername(strUsername);
        ArrayList<Book> borrowedList = new ArrayList<>();
        
        if (user == null) return borrowedList;
        
        for (String strBookId : user.getBorrowedBookIds()) 
        {
            Book book = bookDatabase.findBookById(strBookId);
            if (book != null) 
            {
                borrowedList.add(book);
            }
        }
        
        return borrowedList;
    }
    

    /**
     * Registers a new user with unique username
     * @param strUsername - the desired username
     * @param strPassword - the user's password
     * @param strSecurityQ - the security question text
     * @param strSecurityA - the security question answer
     * @return - true if registration succeeded; false if username already exists
     * @throws IllegalArgumentException if username is empty or password is too short
     */
    public boolean registerUser(String strUsername, String strPassword, String strSecurityQ, String strSecurityA) 
    {
        if (findUserByUsername(strUsername) != null) // Username already exists
        {
            return false;
        }

        if (!validatePassword(strPassword)) // Password validation
        {
            System.out.println("Password must be 8-12 characters with uppercase, lowercase, digit, and special character");
            return false;
        }
        
        User user = new User(strUsername, strPassword, strSecurityQ, strSecurityA);
        userList.add(user);
        FileUtils.saveUsersToCSV(userList);
        return true;
    }
    
    
    /**
     * Checks if a username is available for registration
     * @param username - the username to check
     * @return - true if username is available; false if taken
     */
    public boolean isUsernameAvailable(String username)
    {
        for (User user : userList)
        {
            if (user.getStrUsername().equalsIgnoreCase(username))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * Authenticates a user by username and password
     * @param strUsername - the username to check
     * @param strPassword- the password to verify
     * @return - User object if credentials match; null if not found
     */
    public User loginUser(String strUsername, String strPassword) 
    {
        for (User user : userList)  // Iterate users
        {
            if (user.getStrUsername().equalsIgnoreCase(strUsername)  // Username match
                && user.authenticate(strPassword))  // Password check
            {
                return user;  
            }
        }

        return null;  // No matching user
    }


    /**
     * Recovers a forgotten password using security answer
     * @param strUsername - the username to recover
     * @param strSecurityA - the provided security answer
     * @return - new temporary password if recovery succeeded; null if failed 
     */
    public String recoverPassword(String strUsername, String strSecurityA) 
    {
        User user = findUserByUsername(strUsername);  // Lookup user

        if (user != null && user.validateSecurityAnswer(strSecurityA))  // Validate answer
        {
            String strNewPwd = generateTempPassword();  // Generate temp password
            user.setStrPassword(strNewPwd);  // Update user password
            FileUtils.saveUsersToCSV(userList);  // Persist change

            return strNewPwd;
        }

        return null;  // Recovery failed
    }
    
    
    /**
     * Finds a user by username
     * @param strUsername - the username to search for
     * @return - User object if found; null if not
     */
    public User findUserByUsername(String strUsername) 
    {
        for (User user : userList)  // Iterate users
        {
            if (user.getStrUsername().equalsIgnoreCase(strUsername))  // Match
            {
                return user;  
            }
        }

        return null;  // Not found
    }
    /**
     * Saves all users to the CSV file
     * @param filePath the path of the CSV file
    **/
    public void saveUsersToCsv(String filePath)
    {
        try (PrintWriter writer = new PrintWriter(filePath))
        {
            //Write CSV header
            writer.println("username,password,securityQ,securityA,preferences,borrrowedBookIds,ratedBookIds,ratingwGiven");

            //Wrirw all users
            for (User user : userList)
            {
                writer.println(
                    user.getStrUsername() + "," +
                    user.getStrPassword() + "," +
                    user.getStrSecurityQ() + "," +
                    user.getStrSecurityA() + "," +
                    user.getStrPreferences()+ "," +
                    String.join("|", user.getBorrowedBookIds()) + "," +
                    String.join("|", user.getRatedBookIds()) + "," +
                    user.getRatingsGiven().stream().map(String::valueOf).collect(Collectors.joining("|")));
            }
        }
        
        catch (IOException e)
        {
            System.out.println("Error saving users:" + e.getMessage());
        } 
    }


    /**
     * Generates an 8-character temporary password from a fixed character set
     * @return - generated temporary password
     */
    private String generateTempPassword() 
    {
        String strChars     = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";  // Allowed characters
        StringBuilder sbPwd = new StringBuilder(8);                // Password builder
        Random random       = new Random();                        // Random generator

        for (int intI = 0; intI < 8; intI++)  // Build each character
        {
            int intIndex = random.nextInt(strChars.length());  // Random index
            sbPwd.append(strChars.charAt(intIndex));           // Append char
        }

        return sbPwd.toString();  // Return generated password
    }
    
    
    /**
     * Validates password meets complexity requirements
     * @param strPassword - password to validate
     * @return - true if valid; false otherwise
     */
    private boolean validatePassword(String strPassword) 
    {
        if (strPassword == null || strPassword.length() < 8 || strPassword.length() > 12) // Length check
        {
            return false;
        }

        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false; // Check flags
        for (char c : strPassword.toCharArray()) // Iterate characters
        {
            if (Character.isUpperCase(c)) hasUpper = true; // Check uppercase
            else if (Character.isLowerCase(c)) hasLower = true; // Check lowercase
            else if (Character.isDigit(c)) hasDigit = true; // Check Digit
            else hasSpecial = true;
            
            if (hasUpper && hasLower && hasDigit && hasSpecial) break;
        }
        
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
}