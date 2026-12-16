package util;
import model.Role;
import model.User;
/** Shared authenticated user for the current desktop process. */
public final class Session {
    private static volatile User current;
    // Creates session with the supplied values and prepares its required state.
    private Session(){}

    // Handles the start operation for this utility.
    public static synchronized void start(User user){
        if(user==null||!user.isActive())throw new IllegalArgumentException("An active authenticated user is required.");
        current=user;
    }

    // Creates a transparent panel with the requested layout.
    public static synchronized void clear(){current=null;}

    // Returns whether is logged in is true.
    public static boolean isLoggedIn(){return current!=null;}

    // Returns the current user value.
    public static User getUser(){return current;}

    // Returns the current user id value.
    public static int getUserId(){return current==null?0:current.getId();}

    // Returns the current user name value.
    public static String getUserName(){return current==null?"":current.getFullName();}

    // Returns the current username value.
    public static String getUsername(){return current==null?"":current.getUsername();}

    // Returns the current role value.
    public static Role getRole(){return current==null?Role.STAFF:current.getRole();}

    // Returns whether is admin is true.
    public static boolean isAdmin(){return current!=null&&current.getRole().isAdmin();}

    // Handles the require admin operation for this utility.
    public static void requireAdmin(){if(!isAdmin())throw new SecurityException("Only an Admin can perform this action.");}
}