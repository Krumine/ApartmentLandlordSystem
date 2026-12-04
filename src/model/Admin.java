package model;

import java.util.Set;

public final class Admin extends User {
	
    private static final Set<Permission> PERMISSIONS = Set.of(Permission.values());
    
    public Admin(long id, String username) { super(id, username); }
    
    @Override 
    public Set<Permission> getPermissions(){ 
    	return PERMISSIONS; 
    }
    
    @Override 
    public String getRole() { 
    	
    	return "Admin";
    
    }
}
