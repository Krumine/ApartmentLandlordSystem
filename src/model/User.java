package model;

import java.util.Set;


public abstract class User {
	
    private final long id;      
    private final String username;
    
    

    protected User(long id, String username) {
        this.id = id;
        this.username = Validation.text(username, "Username", 50);
    }

    public final long getId() { 
    	
    	return id; 
    }
    
    public final String getUsername() {
    	
    	return username;
    }
    
    public final boolean can(Permission permission) {
    	
    	return getPermissions().contains(permission); 
    }
    
    public abstract Set<Permission> getPermissions();
    
    
    public abstract String getRole();
    
    
}
