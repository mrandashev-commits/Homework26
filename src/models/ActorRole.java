package models;

import java.util.Objects;

public class ActorRole implements Comparable<ActorRole> {
    private String actorName;
    private String role;

    public ActorRole(String actorName, String role) {
        this.actorName = actorName;
        this.role = role;
    }

    public String getActorName() {
        return actorName;
    }

    public String getRole() {
        return role;
    }

    @Override
    public int compareTo(ActorRole o) {
        int nameCompare = this.actorName.compareToIgnoreCase(o.actorName);
        if (nameCompare != 0) {
            return nameCompare;
        }
        return this.role.compareToIgnoreCase(o.role);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ActorRole actorRole = (ActorRole) o;
        return Objects.equals(actorName.toLowerCase(), actorRole.actorName.toLowerCase())
                && Objects.equals(role.toLowerCase(), actorRole.role.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(actorName.toLowerCase(), role.toLowerCase());
    }

    @Override
    public String toString() {
        return String.format("%-22s -> %s", actorName, role);
    }
}

