package ir.aut.todo.cli;

import java.util.List;

/** A group of related menu options. A new group can be added without changing ConsoleApp. */
public interface MenuSection {

    List<MenuItem> items();
}
