package ch.admin.bazg.prezius.register.adapter.out.persistence.jdbc;

class SequenceNumberSqlException extends RuntimeException {

    public static final String TEMPLATE_MESSAGE = "New sequence number could not be retrieved from database";

    public SequenceNumberSqlException() {
        super(TEMPLATE_MESSAGE);
    }
}
