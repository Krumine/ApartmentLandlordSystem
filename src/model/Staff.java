package model;

import java.util.Set;

public final class Staff extends User {
	
    private static final Set<Permission> PERMISSIONS = Set.of(Permission.DASHBOARD, Permission.TENANTS, Permission.PAYMENTS);
    
    public Staff(long id, String username) { super(id, username); }
    
    @Override public Set<Permission> getPermissions() { 
    	return PERMISSIONS;
    }
    
    @Override public String getRole() { 
    	return "Staff";
    
    }
}
