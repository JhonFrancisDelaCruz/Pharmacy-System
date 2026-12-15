package util;
import model.Role;
import model.User;
/** Shared authenticated user for the current desktop process. */
public final class Session {
    private static volatile User current;
    private Session(){}
    public static synchronized void start(User user){
        if(user==null||!user.isActive())throw new IllegalArgumentException("An active authenticated user is required.");
        current=user;
    }
    public static synchronized void clear(){current=null;}
    public static boolean isLoggedIn(){return current!=null;}
    public static User getUser(){return current;}
    public static int getUserId(){return current==null?0:current.getId();}
    public static String getUserName(){return current==null?"":current.getFullName();}
    public static String getUsername(){return current==null?"":current.getUsername();}
    public static Role getRole(){return current==null?Role.STAFF:current.getRole();}
    public static boolean isAdmin(){return current!=null&&current.getRole().isAdmin();}
    public static void requireAdmin(){if(!isAdmin())throw new SecurityException("Only an Admin can perform this action.");}
}