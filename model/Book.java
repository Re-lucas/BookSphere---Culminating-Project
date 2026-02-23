/**
 * File: Book.java
 * Author: Lucas Wu
 * Date: 2025-08-16
 * 
 * Description:
 *  - Represents a book entity with identification, metadata, and status
 *  - Provides getters for ID, title author, genre, average rating, availability, and borrow count
 *  - Provides setters to update all book fields
 *  - Validates book data format (ID pattern, non-empty fields, rating range)
 *  - Overrides toSring to display formatted book information
 * 
 * Work Log:
 *  2025-08-19 (Lucas Wu):
 *    - Added comprehensive JavaDoc comments for all methods and constructors
 *    - Standardized variable names across the class for consistency
 *    - Enhanced validation logic with detailed error prevention
 *    - Enhanced validation logic with detailed error prevention 
 *    - Improved toString formatting for better readability
 * 
 *  2025-08-17:
 *    - Completed core implementation and passed all validation tests:
 *        - Full getter/setter suite for all book properties
 *        - Comprehensive data validation (ID format, non-empty fields, rating range)
 *        - Formatted string representation with availability status
 *    - Integrated with BookDatabase and RecommendationEngine systems
 */ 


package model;

import java.util.ArrayList;



public class Book 
{
    private String strId;            // Unique book identifier (e.g., B001)
    private String strTitle;         // Book title
    private String strAuthor;        // Book author
    private String strGenre;         // Book genre/category
    private double dblAvgRating;     // Average rating between 0.0 and 5.0
    private boolean isAvailable;     // Availability status
    private int intBorrowCount;      // Total times borrowed
    

    /**
     * Constructs a Book with all properties
     * @param strId          - unique book ID following pattern B### 
     * @param strTitle       - title of the book
     * @param strAuthor      - author of the book
     * @param strGenre       - genre or category of the book
     * @param dblAvgRating   - average rating from 0.0 to 5.0
     * @param isAvailable    - availability flag
     * @param intBorrowCount - number of times this book has been borrowed
     */
    public Book(String strId, String strTitle, String strAuthor, String strGenre,
                double dblAvgRating, boolean isAvailable, int intBorrowCount) 
    {
        this.strId          = strId;
        this.strTitle       = strTitle;
        this.strAuthor      = strAuthor;
        this.strGenre       = strGenre;
        this.dblAvgRating   = dblAvgRating;
        this.isAvailable    = isAvailable;
        this.intBorrowCount = intBorrowCount;
    }
    
    /**
     * Sets the availability status of the book
     * @param available - true if available; false if checked out
     */
    public void setAvailable(boolean available)
    {
        this.isAvailable = available;
    }
    

    /**
     * Sets the book ID
     * @param dblAvgRating - the new average rating
     */
    public void setAvgRating(double dblAvgRating)
    {
        this.dblAvgRating = dblAvgRating;
    }
    

    /**
     * Gets the average rating of the book
     * @return - the average rating (0.0 to 5.0)
     */
    public double getDblAvgRating()
    {
        return dblAvgRating;
    }
    

    /**
     * Checks if the book is available
     * @return - true if available; false if checked out
     */
    public boolean isAvailable()
    {
        return isAvailable;
    }
    

    /**
     * Gets the book ID
     * @return - the book's unique identifier
     */
    public String getStrId() 
    {
        return strId;  
    }


    /**
     * Gets the book title
     * @return - the title
     */
    public String  getStrTitle()        
    { 
        return strTitle; 
    }


    /**
     * Gets the author name
     * @return - the author
     */
    public String  getStrAuthor()       
    { 
        return strAuthor; 
    }


    /**
     * Gets the genre
     * @return the genre
     */
    public String  getStrGenre()        
    { 
        return strGenre; 
    }


    /**
     * Gets the borrow count
     * @return total borrow count
     */
    public int     getIntBorrowCount()  
    { 
        return intBorrowCount; 
    }


    /**
     * Sets the book ID
     * @param strId - the new book ID
     */
    public void setStrId(String strId)                  
    { 
        this.strId = strId; 
    }



    /**
     * Sets the book title
     * @param strTitle - the new title
     */
    public void setStrTitle(String strTitle)            
    { 
        this.strTitle = strTitle; 
    }


    /**
     * Sets the author name
     * @param strAuthor - the new author
     */
    public void setStrAuthor(String strAuthor)          
    { 
        this.strAuthor = strAuthor; 
    }


    /**
     * Sets the genre
     * @param strGenre - the new genre
     */
    public void setStrGenre(String strGenre)            
    { 
        this.strGenre = strGenre; 
    }


    /**
     * Sets the average rating
     * @param dblAvgRating - the new average rating
     */
    public void setDblAvgRating(double dblAvgRating) {
        // Validate and clamp rating to 0.0-5.0 range
        double clampedRating = Math.max(0.0, Math.min(5.0, dblAvgRating));
        // Round to one decimal place for consistency
        this.dblAvgRating = Math.round(clampedRating * 10) / 10.0;
    }
    
    
    /**
     * Gets the average rating
     * @return - the average rating
     */
    public double getdblGetRating()
    {
        return dblAvgRating;
    }
   

    /**
     * Sets the borrow count
     * @param intBorrowCount - the new borrow count
     */
    public void setIntBorrowCount(int IntBorrowCount)   
    { 
        this.intBorrowCount = intBorrowCount; 
    }


    /**
     * Validates the book's properties:
     *  - ID matches B\\d{3}
     *  - Title, author, genre are non-null and non-empty
     *  - Average rating between 0.0 and 5.0
     * @return true if valid; false otherwise
     */
    public boolean validateBook() 
    {
        if (strId == null || !strId.matches("B\\d{3}"))  // ID format check
        {
            return false;  
        }

        if (strTitle == null || strTitle.isEmpty()        // Title non-empty
            || strAuthor == null || strAuthor.isEmpty()   // Author non-empty
            || strGenre == null || strGenre.isEmpty())    // Genre non-empty
        {
            return false;  
        }

        if (dblAvgRating < 0.0 || dblAvgRating > 5.0)     // Rating range
        {
            return false;  
        }

        return true;  
    }


    /**
     * Formats the book details for display
     * @return formatted string representing the book
     */
    @Override
    public String toString() 
    {
        String strStatus = isAvailable ? "Available" : "Checked out";  // Status text
        return String.format(
            "Book[%s] %s by %s — %s, Rating: %.1f, Borrowed %d times, %s",
            strId, strTitle, strAuthor, strGenre,
            dblAvgRating, intBorrowCount, strStatus
        );
    }
}