CREATE TABLE IF NOT EXISTS membre (
    id VARCHAR(20) PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    categorie VARCHAR(50) NOT NULL,
    email VARCHAR(150) UNIQUE,
    phone VARCHAR(20) default NULL,
    matricule VARCHAR(20) default NULL,
    domaine VARCHAR(100) default NULL,
    isrouge BOOLEAN,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
    );

CREATE TRIGGER IF NOT EXISTS generate_id
    AFTER INSERT ON membre
    FOR EACH ROW
    WHEN NEW.id IS NULL
BEGIN
UPDATE membre
SET id = 'EMP' || printf('%06d', NEW.rowid)
WHERE rowid = NEW.rowid;
END;


CREATE INDEX IF NOT EXISTS idx_personnel_nom_prenom ON membre(nom, prenom);
CREATE INDEX IF NOT EXISTS idx_personnel_categorie ON membre(categorie);
CREATE INDEX IF NOT EXISTS idx_personnel_email ON membre(email);