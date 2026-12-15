package util;
import model.Role;
import model.User;
/** Shared authenticated user for the current desktop process. */
public final class Session {
    private static volatile User current;
    private Session(){}
    // Performs start as part of this class's responsibility.
    public static synchronized void start(User user){
        if(user==null||!user.isActive())throw new IllegalArgumentException("An active authenticated user is required.");
        current=user;
    }
    // Removes the requested  while preserving related data rules.
    public static synchronized void clear(){current=null;}
    // Checks is logged in and returns whether the condition is satisfied.
    public static boolean isLoggedIn(){return current!=null;}
    // Retrieves user for the current operation.
    public static User getUser(){return current;}
    // Retrieves user id for the current operation.
    public static int getUserId(){return current==null?0:current.getId();}
    // Retrieves user name for the current operation.
    public static String getUserName(){return current==null?"":current.getFullName();}
    // Retrieves username for the current operation.
    public static String getUsername(){return current==null?"":current.getUsername();}
    // Retrieves role for the current operation.
    public static Role getRole(){return current==null?Role.STAFF:current.getRole();}
    // Checks is admin and returns whether the condition is satisfied.
    public static boolean isAdmin(){return current!=null&&current.getRole().isAdmin();}
    // Performs require admin as part of this class's responsibility.
    public static void requireAdmin(){if(!isAdmin())throw new SecurityException("Only an Admin can perform this action.");}
}