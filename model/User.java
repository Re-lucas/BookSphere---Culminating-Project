/**
 * File: User.java
 * Author: Lucas Wu
 * Date: 2025-08-16
 *
 * Description:
 *  - Represents an application user with credentials and security information
 *  - Provides methods for authenticating password and validating security answer
 *  - Allows updating password and managing user preferences
 *  - Overrides toString to display username and preference summary
 * 
 * Work Log:
 *  2025-08-20 （Lucas Wu）:
 * - Removed ratings ArrayList and addRating method to prevent data inconsistency with CSV storage format that only contains average ratings
 * - Enhanced setDblAvgRating with validation and rounding:
 *      - Added range clamping (0.0-5.0)
 *      - Added one-decimal-place rounding for consistency

 * 2025-08-20 (Thakshanyaa J)
 *     - Removed redundant CSV methods that performed same actions as methods within FileUtils
 *     - Removed duplicate methods
 * 
 * 2025-08-20 (Harun Latif)
 *      - Contructed user to stay in user.csv even after code ends
 *      - Created Array lists so ratings would be remembered
 *      - increased size of csv file
 *      - reimplemented code to work with varying datasets
 * 
 * 
 * 2025-08-19 (Thakshanyaa J):
 *      - Added setter method for borrowed books ArrayList
 *      - Modified mismatched naming conventions/variable names
 * 
 * 2025-08-19(Harun Latif):
 *      - Implementing the return function of books
 *      - Added ArrayList of borrowed books
 *      - Addded a section to the menu that the user can use
 * 
 *  2025-08-18(Lucas Wu):
 *    - Added comprehensive JavaDoc comments for all methods and fields
 *    - Refactored variable names for consistency and clarity
 *    - Enhanced method documentation for authentication and validation
 *  
 *  2025-08-17 (Lucas Wu):
 *    - Conducted thorough testing of all user operations:
 *        - Password authentication
 *        - Security answer validation
 *        - Preference management
 *    - Verified correct behavior of toString representation
 *  
 *  2025-08-16 (Lucas Wu):
 *    - Initial implementation of core user model:
 *        - User credential storage (username/password)
 *        - Security question/answer mechanism
 *        - Preference management system
 *        - Authentication and validation methods
 * 
 **/
package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class User 
{
    private String strUsername;    // User's unique username
    private String strPassword;    // User's password
    private String strSecurityQ;   // Security question text
    private String strSecurityA;   // Security question answer
    private String strPreferences; // User's preference string
    private ArrayList<String> strBorrowedBookIds; //Displays the borrowed books
    private ArrayList<String> strRatedBookIds; //BookIds Rated
    private ArrayList<Integer> intRatingsGiven; //ratings corresponding to the books
    
    /**
     * Constructs a new User with provided credentials and security info
     * @param strUsername   - the user's username
     * @param strPassword   - the user's password
     * @param strSecurityQ  - the security question
     * @param strSecurityA  - the security question answer
     */
    public User(String strUsername, String strPassword, String strSecurityQ, String strSecurityA) 
    {
        this.strUsername    = strUsername;
        this.strPassword    = strPassword;
        this.strSecurityQ   = strSecurityQ;
        this.strSecurityA   = strSecurityA;
        this.strPreferences = "";  // Default: no preferences
        this.strBorrowedBookIds = new ArrayList<>();
        this.strRatedBookIds = new ArrayList<>();
        this.intRatingsGiven = new ArrayList<>();
    }

    
    /**
     * Gets the Rated Books Ids
     * @return - RatedBookIds
    **/
    public ArrayList<String> getRatedBookIds()
    {
        return this.strRatedBookIds;
    }
    
    /**
     * Setts the Rated Book Ids
     * @param ratedBookIds the list of rated book IDs
    **/
    public void setRatedBookIds(ArrayList<String> ratedBookIds)
    {
        this.strRatedBookIds = ratedBookIds;
    }
    
    /**
     * Gets the Ratings Given
     * @return intRatingsGiven
    **/
    public ArrayList<Integer> getRatingsGiven()
    {
        return this.intRatingsGiven;
    }
    
    /**
     * Sets the Ratings Given
     * @returns intRaringsGiven
    **/
    public void setRatingsGiven(ArrayList<Integer> intRatingsGiven)
    {
        this.intRatingsGiven = intRatingsGiven;
    }

    /**
     * Gets the user's username
     * @return - the username
     */
    public String getStrUsername() 
    {
        return strUsername;
    }
    
    /**
     * Sets the username of this user
     * @param strUsername the new username
    **/
    public void setStrUsername(String strUsername)
    {
        this.strUsername = strUsername;
    }

    /**
     * Gets the user's password
     * @return - the password
     */
    public String getStrPassword() 
    {
        return strPassword;
    }

    /**
     * Gets the security question for password recovery
     * @return - the security question
     */
    public String getStrSecurityQ() 
    {
        return strSecurityQ;
    }


    /**
     * Gets the security answer for password recovery
     * @return - the security answer
     */
    public String getStrSecurityA() 
    {
        return strSecurityA;
    }


    /**
     * Gets the user's preferences
     * @return - the preferences string or empty if none
     */
    public String getStrPreferences() 
    {
        return strPreferences;
    }


    /**
     * Updates the user's password
     * @param strPassword - the new password to set
     */
    public void setStrPassword(String strPassword) 
    {
        this.strPassword = strPassword;
    }


    /**
    * Updates the user's preference string
    * @param strPreferences - the new preferences
    **/
    public void setStrPreferences(String strPreferences) 
    {
        this.strPreferences = strPreferences;
    }
    
    /**
     * Gets the books borrowed list
     * @return the books that the User borrows
    **/
    
    public ArrayList<String> getBorrowedBookIds()
    {
        return this.strBorrowedBookIds;
    }
    
    /**
     * Sets the books borrowed list
     * @return the books that the User borrows
    **/
    public void setBorrowedBookIds(ArrayList<String> strBorrowedBookIds) 
    {
        this.strBorrowedBookIds = strBorrowedBookIds;
    }
    
    /**
     * Adds borrowed books to user
     * @param strBookId - the Id of borrowed book
    **/
    public void addBorrowedBook(String strBookId)
    {
        strBorrowedBookIds.add(strBookId);
    }
    
    
    /**
     * Adds rating to User history
    **/
    public void addRating(String strBookId, int intRating)
    {
        //If rated, update existing rating
        int intIndex = strRatedBookIds.indexOf(strBookId);
        if (intIndex >= 0)
        {
            intRatingsGiven.set(intIndex, intRating);
        }
        else
        {
            strRatedBookIds.add(strBookId);
            intRatingsGiven.add(intRating);
        }
    }

    /**
     * Authenticates the user by comparing input password
     * @param strInputPassword - the password provided for authentication
     * @return - true if passwords match; false otherwise
     */
    public boolean authenticate(String strInputPassword) 
    {
        return strPassword.equals(strInputPassword);  // Verify exact match
    }


    /**
     * Validates the user's security answer (case-insensitive)
     * @param strInputAnswer - the answer provided for security question
     * @return - true if answers match; false otherwise
     */
    public boolean validateSecurityAnswer(String strInputAnswer) 
    {
        return strSecurityA.equalsIgnoreCase(strInputAnswer);  // Ignore case differences
    }
    
    /**
     * Returns a book and removes it from the borrowed list
     * @param strBookId - the Id of the book to return
     * @return - true if the book was successfully returned, false if the book was not found in the borrowed list
     */
    public boolean returnBook(String strBookId)
    {
        return strBorrowedBookIds.remove(strBookId);
    }


    /**
     * Returns a formatted string representation of the user
     * @return - string showing username and preferences summary
     */
    @Override
    public String toString() 
    {
        String strPrefsDisplay = strPreferences.isEmpty() ? "None" : strPreferences;  // Fallback display
        return String.format("User[%s], Prefs: %s, Borrowed: %s, Rated: %s", strUsername, strPrefsDisplay, strBorrowedBookIds, strRatedBookIds);
    }
}