package model;

public final class Tenant {
    private final long id;
    private final String fullName;
    private final String contactNumber;
    private final String identificationNumber;
    private final String emergencyContact;
    private final String emergencyContactNumber;
    private final boolean archived;

    public Tenant(long id, String name, String contact, String identification, String emergency, String emergencyNumber) {
        this(id, name, contact, identification, emergency, emergencyNumber, false);
    }

    public Tenant(long id, String name, String contact, String identification, String emergency, String emergencyNumber, boolean archived) {
        this.id = id;
        this.fullName = Validation.text(name, "Tenant name", 150);
        String phone = Validation.text(contact, "Contact number", 30).replaceAll("[\\s()\\-]", "");
        if (!phone.matches("\\+?[0-9]{7,15}"))
            throw new IllegalArgumentException("Contact number must contain 7 to 15 digits, with an optional + prefix.");
        this.contactNumber = phone;
        this.identificationNumber = Validation.optional(identification, "ID number", 80);
        this.emergencyContact = Validation.optional(emergency, "Emergency contact", 150);
        String emergencyPhone = Validation.optional(emergencyNumber, "Emergency contact number", 30).replaceAll("[\\s()\\-]", "");
        if (!emergencyPhone.isBlank() && !emergencyPhone.matches("\\+?[0-9]{7,15}"))
            throw new IllegalArgumentException("Emergency contact number must contain 7 to 15 digits, with an optional + prefix.");
        this.emergencyContactNumber = emergencyPhone;
        this.archived = archived;
    }

    public long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getContactNumber() { return contactNumber; }
    public String getIdentificationNumber() { return identificationNumber; }
    public String getEmergencyContact() { return emergencyContact; }
    public String getEmergencyContactNumber() { return emergencyContactNumber; }
    public boolean isArchived() { return archived; }
}
