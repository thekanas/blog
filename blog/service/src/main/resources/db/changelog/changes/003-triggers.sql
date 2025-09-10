-- liquibase formatted sql

-- changeset developer:3-1 splitStatements:false
CREATE OR REPLACE FUNCTION log_post_changes()
    RETURNS TRIGGER AS $BODY$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO post_audit_log (post_id, action, new_title, changed_at)
        VALUES (NEW.id, 'CREATE', NEW.title, NOW());
    ELSIF TG_OP = 'UPDATE' THEN
        IF OLD.title IS DISTINCT FROM NEW.title THEN
            INSERT INTO post_audit_log (post_id, action, old_title, new_title, changed_at)
            VALUES (NEW.id, 'UPDATE', OLD.title, NEW.title, NOW());
        END IF;
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO post_audit_log (post_id, action, old_title, changed_at)
        VALUES (OLD.id, 'DELETE', OLD.title, NOW());
    END IF;
    RETURN NULL;
END;
$BODY$ LANGUAGE plpgsql;

-- changeset developer:3-2
CREATE OR REPLACE TRIGGER post_audit_trigger
    AFTER INSERT OR UPDATE OR DELETE ON posts
    FOR EACH ROW EXECUTE FUNCTION log_post_changes();