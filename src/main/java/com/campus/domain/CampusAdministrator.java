package com.campus.domain;

import java.util.Objects;

/** Campus staff member permitted to manage study-room information. */
public final class CampusAdministrator {
    private final String adminId;
    private final String name;

    public CampusAdministrator(String adminId, String name) {
        if (adminId == null || adminId.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Administrator ID and name are required");
        }
        this.adminId = adminId.trim();
        this.name = name.trim();
    }

    public String getAdminId() { return adminId; }
    public String getName() { return name; }

    @Override public boolean equals(Object other) {
        return this == other || (other instanceof CampusAdministrator admin
                && adminId.equals(admin.adminId));
    }
    @Override public int hashCode() { return Objects.hash(adminId); }
    @Override public String toString() { return name + " (" + adminId + ")"; }
}
