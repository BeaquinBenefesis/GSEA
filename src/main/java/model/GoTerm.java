package model;

import java.util.ArrayList;
import java.util.Objects;

public class GoTerm {
    private final String id;
    private final String name;
    private final ArrayList<GoTerm> parents = new ArrayList<>();
    private final ArrayList<GoTerm> children = new ArrayList<>();

    public GoTerm(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void addChild(GoTerm child) {
        children.add(child);
    }

    public void addParent(GoTerm parent) {
        parents.add(parent);
    }

    public ArrayList<GoTerm> getChildren() {
        return children;
    }

    public ArrayList<GoTerm> getParents() {
        return parents;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return id + ": " + name;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof GoTerm)) return false;
        return Objects.equals(id, ((GoTerm) obj).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
