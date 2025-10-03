CREATE TABLE IF NOT EXISTS personnel (
                                         matricule VARCHAR(20) PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    categorie VARCHAR(50) NOT NULL,
    email VARCHAR(150) UNIQUE,
    phone VARCHAR(20) default NULL,
    domaine VARCHAR(100) default NULL,
    isrouge BOOLEAN,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
    );

CREATE TRIGGER IF NOT EXISTS generate_matricule
    AFTER INSERT ON personnel
    FOR EACH ROW
    WHEN NEW.matricule IS NULL
BEGIN
UPDATE personnel
SET matricule = 'EMP' || printf('%06d', NEW.rowid)
WHERE rowid = NEW.rowid;
END;


CREATE INDEX IF NOT EXISTS idx_personnel_nom_prenom ON personnel(nom, prenom);
CREATE INDEX IF NOT EXISTS idx_personnel_categorie ON personnel(categorie);
CREATE INDEX IF NOT EXISTS idx_personnel_email ON personnel(email);