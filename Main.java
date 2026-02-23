/**
 * File: Main.java
 * Author: Lucas Wu
 * Date: 2025-08-16
 * 
 * Description：
 *  - Serves as the command-line interface for the Book Recommendation System.
 *  - Manages user authentication, registration and password recovery.
 *  - Displays user authentication, registration, and password recovery.
 *  - Delegates search, recommendation, borrowing and reporting tasks to dedicated services.
 * 
 * 
 * Work Log:
 *  2025-08-20 (Lucas Wu):
 * Modify the borrowing operation in Main.java: Use the borrowBook method of UserManager instead of directly operating on the object.
 * Modify the book return operation in Main.java: Use the returnBook method of UserManager and handle the rating through RecommendationEngine.
 * Make sure the "Work" directory exists: all CSV files (books.csv, users.csv, ratings.csv) must be located in the "Work" folder under the project root directory. If the Work directory does not exist, the program may not be able to load or save data.
 * 
 *  2025-08-20 (Thakshanyaa J):
 *   - Removed password verification content from Main and relocated it in order to ensure code flow
 *   - User is no longer able to re-enter passwords until one is verified but they are given password requirements at the start
 * 
 *  2025-08-20 (Lucas Wu):
 *    - Uniformly use the file path methods defined in FileUtils (such as getBookFilePath()) to avoid hard coding. And ensure that all save operations are carried out through a unified API (such as bookDatabase.saveBooks()), rather than directly calling the CSV save method.
 *       - Modified points: borrowBook(), showUserMenu()
 * 
 *  2025-08-19 (Harun Latif)
 *      - Added cases 6 and 7
 *              - changes can be found 2nd Main Menu
 *      - Users now able to borrow and return books, and look at the books they've borrowed
 *      - implemented collection list
 *      - Main menu for acccount settings
 *              - implemented change username
 *              - implemented change password
 *              - implemented add Preference
 *              - implemeted delete user
 *      - Moved rate function to return function
 *      - edited code for clarity
 *      - bog fixex
 * 
 *  2025-08-19 (Thakshanyaa J)
 *      - Updated user password requirements to increase security
 *          - changes can be found in registerUser()
 *      - Added a feature that limits incorrect login attempts to 3 chances
 *          - changes can be found in loginUser()
 *      - Updated account recovery attempts to maximum 3
 *          - changes can be found in recoverPassword()
 * 
 *  2025-08-19 (Lucas Wu):
 *    - Performed additional code refinements and optimizations:
 *        - Enhanced error messages for better user guidance
 *        - Standardized user prompts acoross all interactions
 *        - Improved code docimentation cosistency
 *        - Cpnducted final system integration testing
 * 
 *  2025-08-18 (Lucas Wu):
 *    - Renamed variables for consistency (currentUserobj to objCurrentUser, isAdminFlag to isAdmin)
 *    - Renamed methods for clarity (doSearch to performSearch, showPopular to showPopularBooks)
 *    - Normalized inline comments and documentation
 *       - Added detailed JavaDoc comments for all methods and classes
 * 
 *  2025-08-17 (Lucas Wu):
 *    - Completed implementation of the command-line interface:
 *        - User authentication, registration, and password recovery flows
 *        - Book search, borrowing and recommendation features
 *        - Administrator reporting functions
 *        - Menu navigation system for both user and admin roles
 */

import java.util.ArrayList;
import java.util.Scanner;

import model.User;
import model.Book;
import service.UserManager;
import util.FileUtils;
import service.BookDatabase;
import service.RecommendationEngine;
import service.SearchService;
import service.ReportGenerator;



public class Main 
{
    private UserManager userManager;          // Manages user accounts and authentication
    private BookDatabase bookDatabase;       // Stores and retrieves book records
    private RecommendationEngine recommendationEngine;  // Generates personalized recommendations
    private SearchService searchService;      // Provides keyword-based book search
    private ReportGenerator reportGenerator; // Produces various analytical reports
    private User objCurrentUser;             // Holds currently logged-in user (null if none)
    private boolean isAdmin = false;         // Flag for administrator session
    private Scanner input = new Scanner(System.in);  // Reads input from command line


    /**
     * Program entry point
     * Instantiates Main and starts the run loop
     */
    public static void main(String[] args) 
    {
        new Main().run();
    }


    /**
     * Main application loop
     * Initializes system components and displays welcome screen
     * Handles user login, registration, and menu navigation
     */
    public void run() 
    {
        initializeSystem();
        showWelcomeScreen();

        while (true) 
        {
            if (objCurrentUser == null) 
            {
                showLoginMenu();
            } 
            else if (isAdmin) 
            {
                showAdminMenu();
            } 
            else 
            {
                showUserMenu();
            }
        }
    }


    /**
     * Initializes all system components:
     *  - UserManager for user accounts
     */
    private void initializeSystem() 
    {
        bookDatabase         = new BookDatabase();          // Initialize book database
        userManager          = new UserManager(bookDatabase);  // Pass bookDatabase
        recommendationEngine = new RecommendationEngine(bookDatabase); // Initialize recommendation engine
        searchService        = new SearchService(bookDatabase); // Initialize search service
        reportGenerator      = new ReportGenerator(bookDatabase, userManager); // Initialize report generator
        objCurrentUser       = null; // No user logged in initially
        isAdmin              = false; // No admin session initially
    }


    /**
     * Displays welcome screen with system title and description
     */
    private void showWelcomeScreen() 
    {
        System.out.println("\n\n===== Book Recommendation System =====");
        System.out.println("   Wise Reading · Personality Discovery\n");
    }


    /**
     * Displays login menu with authentication options
     */
    private void showLoginMenu() 
    {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Forget Password");
        System.out.println("4. Exit System");
        
        int intChoice = readInt("Select operation: ", 1, 4);

        switch (intChoice) 
        {
            case 1: 
                loginUser(); 
                break;
                
            case 2: 
                registerUser(); 
                break;
                
            case 3: 
                recoverPassword(); 
                break;
                
            case 4:
                System.out.println("\nThank you for using our system. Goodbye!");
                System.exit(0);
        }
    }


    /**
     * Authenticates user and sets session state
     */
    private void loginUser() 
    {
        String strUsername = readInputLine("Username: ");
        String strPassword = readInputLine("Password: ");

        // Hardcoded administrator credentials
        if ("admin".equals(strUsername) && "admin123".equals(strPassword)) 
        {
            objCurrentUser = new User("admin", "admin123", "", "");
            isAdmin        = true;
            System.out.println("\nAdministrator login successful!");
            return;
        }

        // Regular user login
        int intFailedLoginAttempts = 0;
        while (true) 
        {
            User objUser = userManager.loginUser(strUsername, strPassword);
            
            //ensuring user only has 3 login attempts for security purposes
            if (objUser == null) 
            {
                intFailedLoginAttempts++;
                System.out.println("\nLogin failed: Incorrect credentials");
                System.out.println(intFailedLoginAttempts + "/3 attempts used.\n");
                
                if (intFailedLoginAttempts == 3) 
                {
                    System.out.println("Three failed entries have occurred. Please try again later.");
                    break;
                }
                
                strUsername = readInputLine("Enter username: ");
                strPassword = readInputLine("Enter password: ");
            } 
            else 
            {
                objCurrentUser = objUser;
                isAdmin = false;
                System.out.println("\nWelcome back " + strUsername + "!");
                break; 
            }
        }
    }


    /**
     * Registers new user with security information
     */
    private void registerUser() 
    {
        System.out.println("\n--- New User Registration ---");
        String strUsername = readInputLine("Set username: ");
        String strPassword = readInputLine("Set password: ");
        String strSecurityQ = readInputLine("Security question: ");
        String strSecurityA = readInputLine("Security answer: ");

        if (userManager.registerUser(strUsername, strPassword, strSecurityQ, strSecurityA)) 
        {
            System.out.println("\nRegistration successful!");
        } 
        else 
        {
            System.out.println("\nRegistration failed: Username already exists or invalid password");
        }
    }
    

    /**
     * Recovers password using security question
     * Ensures user cannot attempt to login more than 3 times 
     */
    private void recoverPassword() 
    {
        System.out.println("\n--- Password Recovery ---");
        String strUsername;
        String strSecurityA;
        int intRecoveryAttempts = 0;
        
        //allows 3 consecutive entry attempts before user is automatically removed from process
        while(true)
        {
            if(intRecoveryAttempts == 3)
            {
                System.out.println("Three invalid attempts have occurred. Please try again later.");
                break;
            }
            
            strUsername = readInputLine("Username: ");
            strSecurityA = readInputLine("Security answer: ");
    
            String strNewPwd = userManager.recoverPassword(strUsername, strSecurityA);
            if (strNewPwd != null) 
            {
                System.out.println("\nPassword reset successful! Temporary password: " + strNewPwd);
                System.out.println("Please change your password after login");
                break;
            } 
            else 
            {
                intRecoveryAttempts++;
                System.out.println("Recovery failed: Invalid credentials");
                System.out.println(intRecoveryAttempts + "/3 attempts used. \n"); //displaying attempt count
            }
        }
    }


    /**
     * Displays regular user menu with operational options
     */
    private void showUserMenu() 
    {
        System.out.println("\n--- User Menu ---");
        System.out.println("1. Search Books");
        System.out.println("2. Popular Books");
        System.out.println("3. Personalized Recommendations");
        System.out.println("4. Collection List");
        System.out.println("5. Borrow Books");
        System.out.println("6. Return Books");
        System.out.println("7. View Borrowed Books");
        System.out.println("8. Account Settings");
        System.out.println("9. Log Out");
        
        int intChoice = readInt("Select operation: ", 1, 9);

        switch (intChoice) 
        {
            case 1: 
                performSearch(); 
                break;
                
            case 2: 
                showPopularBooks(); 
                break;
                
            case 3: 
                showPersonalizedRecommendations(); 
                break;
                
            case 4: 
                System.out.println("\n--- Collection List (All Books) ---");
                ArrayList<Book> allBooks = bookDatabase.getAllBooks();
                System.out.println("Total Books: " + allBooks.size());
                
                for (Book bookItem : allBooks)
                {
                    System.out.println(bookItem.getStrId() + " - " + bookItem.getStrTitle() + " by " + bookItem.getStrAuthor());
                }
                break;
                
            case 5: 
                borrowBook(); 
                break;
                
            //Return Book    
            case 6:
                String strBookId = readInputLine("Enter Book ID to Return: ");
                boolean success = userManager.returnBook(objCurrentUser.getStrUsername(), strBookId);
                if (success) 
                {
                    System.out.println("Book returned successfully!");
                    Book book = bookDatabase.findBookById(strBookId);

                    // Prompt for rating if book exists
                    if (book != null) 
                    {
                        String response = readInputLine("Would you like to rate this book (yes/no)?: ").toLowerCase();

                        // If user wants to rate the book
                        if (response.equals("yes") || response.equals("y")) 
                        {
                            int intRating = readInt("Enter rating (1 - 5): ", 1, 5);
                            recommendationEngine.addRating(objCurrentUser.getStrUsername(), strBookId, intRating); // Add rating to recommendation engine
                            System.out.println("Thank you for rating!");
                        } 
                        else 
                        {
                            System.out.println("No rating given. Thank you!");
                        }
                    }
                } else {
                    System.out.println("You have not borrowed this book or ID is wrong.");
                }
                break;
                
            //View Borrowed Books
            case 7: 
                ArrayList<Book> borrowedBooks = userManager.getBorrowedBooks(objCurrentUser.getStrUsername());
                if (borrowedBooks.isEmpty())
                {
                    System.out.println("You have not borrowed any books.");
                }
                else
                {
                    System.out.println("Your borrowed books are: ");
                    for (Book borrowedBook : borrowedBooks)
                    {
                        System.out.println(borrowedBook.getStrId() + " - " + borrowedBook.getStrTitle() + " by " + borrowedBook.getStrAuthor());
                    }
                }
                
                break;
                
                
            case 8: 
                accountSettings();
                break;
                
            case 9:
                objCurrentUser = null;
                System.out.println("\nSuccessfully logged out");
        }
    }


    /**
     * Allows user to change name, password, preferences or delete account
    **/
    
    private void accountSettings()
    {
        while (true)
        {
            System.out.println("\n --- Account Settings ---");
            System.out.println("1. Change Username");
            System.out.println("2. Change Password");
            System.out.println("3. Change Preferences");
            System.out.println("4. Delete Account");
            System.out.println("5. Return to User Menu");
            
            int intChoice = readInt("Select operation: ", 1, 5);
            
        switch (intChoice)
        {
            //change username
            case 1: 
                String newUsername = readInputLine("Enter new username: ");
                if(userManager.isUsernameAvailable(newUsername))
                {
                    objCurrentUser.setStrUsername(newUsername);
                    // Save updated user information
                    FileUtils.saveUsersToCSV(userManager.getAllUsers());
                    System.out.println("Username updated successfully!");
                }
                else
                {
                    System.out.println("Username already taken, try another");
                }
                break;
            //change password
            case 2:
                String strOldPassword = readInputLine("Enter Current Password: ");
                if (objCurrentUser.authenticate(strOldPassword))
                {
                    String strNewPassword = readInputLine("Enter your new preferences: ");
                    objCurrentUser.setStrPassword(strNewPassword);
                    // Save updated user password
                    FileUtils.saveUsersToCSV(userManager.getAllUsers());
                    System.out.println("Password updated successfully!");
                }
                else
                {
                    System.out.println("Incorrect current password!");
                }
                break;
            //Change preferences
            case 3:    
                String newPrefs = readInputLine("Enter your new preferences: ");
                objCurrentUser.setStrPreferences(newPrefs);
                // Save updated user preferences
                FileUtils.saveUsersToCSV(userManager.getAllUsers());
                System.out.println("Preferences updated successfully!");
                break;
            case 4:
                String confirm = readInputLine("Are you sure you want to delete your account? (yes/no): ");
                if (confirm.equals("yes") || confirm.equals("y"))
                {
                    userManager.deleteUser(objCurrentUser.getStrUsername());
                    objCurrentUser = null;
                    System.out.println("Your account has been deleted");
                    return;
                }
                break;
            case 5:
                return;
            }
        }
    }
    
    /**
     * Displays administrator menu with reporting options
     */
    private void showAdminMenu() 
    {
        System.out.println("\n--- Administrator Console ---");
        System.out.println("1. Popular Books Report");
        System.out.println("2. Author Popularity Analysis");
        System.out.println("3. Genre Usage Statistics");
        System.out.println("4. User Activity Report");
        System.out.println("5. Export Reports (Coming Soon)");
        System.out.println("6. Return to Login");
        
        int intChoice = readInt("Select operation: ", 1, 6);

        switch (intChoice) 
        {
            case 1:
                System.out.println(reportGenerator.generatePopularBooksReport(10));
                break;
                
            case 2:
                System.out.println(reportGenerator.generateAuthorPopularityReport());
                break;
                
            case 3:
                System.out.println(reportGenerator.generateGenreUsageReport());
                break;
                
            case 4:
                System.out.println(reportGenerator.generateUserActivityReport());
                break;
                
            case 5:
                System.out.println("\nExport feature coming soon");
                break;
                
            case 6:
                objCurrentUser = null;
                isAdmin = false;
                System.out.println("\nReturned to login screen");
        }
    }
    
    
    /**
     * Performs book search using keywords
     */
    private void performSearch() 
    {
        String strKeyword = readInputLine("Enter search keywords: ");
        ArrayList<Book> bookList = searchService.smartSearch(strKeyword);

        System.out.println("\nFound " + bookList.size() + " books:");
        for (Book book : bookList) 
        {
            System.out.println("  - " + book);
        }
    }


    /**
     * Displays top popular books
     */
    private void showPopularBooks() 
    {
        ArrayList<Book> popularBookList = bookDatabase.getPopularBooks(10);

        System.out.println("\nTOP 10 Popular Books");
        for (Book book : popularBookList) 
        {
            System.out.println("  - " + book);
        }
    }


    /**
     * Displays personalized recommendations
     */
    private void showPersonalizedRecommendations() 
    {
        ArrayList<Book> recommendationList = (ArrayList<Book>) recommendationEngine.generateRecommendations(
            objCurrentUser.getStrUsername(), 5);

        System.out.println("\nRecommended For You:");
        for (Book book : recommendationList) 
        {
            System.out.println("  - " + book);
        }
    }
    

    /**
     * Allows user to borrow a book by ID
     * Updates book availability and user borrow count
     * @returns true if successful, false if book not available or ID is wrong
     */
    private void borrowBook() 
    {
        String strBookId = readInputLine("Enter book ID to borrow: ");
        boolean success = userManager.borrowBook(objCurrentUser.getStrUsername(), strBookId);
        if (success) 
        {
            System.out.println("Book borrowed successfully!");
        } 
        else 
        {
            System.out.println("Book not available or ID is wrong");
        }
    }

    
    /**
     * Reads validated integer within range 
     * @param strPrompt - message to display
     * @param intMin - inclusive lower bound
     * @param intMax - inclusive upper bound
     * @return - validated integer
     */
    private int readInt(String strPrompt, int intMin, int intMax) 
    {
        while (true) 
        {
            try 
            {
                System.out.print(strPrompt);
                int intValue = Integer.parseInt(input.nextLine());
                
                if (intValue >= intMin && intValue <= intMax) 
                {
                    return intValue;  // Valid input
                }
                
                System.out.println("Please enter a number between " + intMin + " and " + intMax);
            } 
            catch (NumberFormatException e) 
            {
                System.out.println("Invalid input. Please enter integers only");
            }
        }
    }


    /**
     * Reads trimmed input line 
     * @param strPrompt - message to display
     * @return - user input string
     */
    private String readInputLine(String strPrompt) 
    {
        System.out.print(strPrompt);
        return input.nextLine().trim();  // Remove leading/trailing whitespace
    }
}