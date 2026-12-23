package com.library.domain.item;

import com.library.domain.Identified;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** The composite: a shelf area that holds items and smaller sections. */
public class Section implements CatalogNode, Identified {
    private final long id;
    private final String name;
    private final List<CatalogNode> children = new ArrayList<>();

    public Section(long id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A section needs a name");
        }
        this.id = id;
        this.name = name.strip();
    }

    public void add(CatalogNode node) {
        Objects.requireNonNull(node, "node");
        if (contains(node, this)) {
            throw new IllegalArgumentException("A section cannot be placed inside itself");
        }
        if (children.contains(node)) {
            throw new IllegalArgumentException("Already in section " + name);
        }
        children.add(node);
    }

    private static boolean contains(CatalogNode tree, CatalogNode wanted) {
        return tree == wanted || tree.children().stream().anyMatch(child -> contains(child, wanted));
    }

    @Override
    public int countAvailable() {
        return children.stream().mapToInt(CatalogNode::countAvailable).sum();
    }

    @Override
    public List<CatalogNode> children() {
        return List.copyOf(children);
    }

    @Override
    public long id() {
        return id;
    }

    public String name() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
