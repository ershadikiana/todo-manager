package ir.aut.todo.cli;

/** The input has ended, so the program must stop. */
class InputClosedException extends RuntimeException {

    InputClosedException() {
        super("End of input");
    }
}
