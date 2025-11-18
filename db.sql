CREATE TABLE IF NOT EXISTS membre (
    id VARCHAR(20) PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    categorie VARCHAR(50) NOT NULL,
    email VARCHAR(150) UNIQUE,
    phone VARCHAR(20) default NULL,
    domaine VARCHAR(100) default NULL,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
    isrouge BOOLEAN,
    matricule VARCHAR(20) default NULL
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

create table admin_password(
                               password varchar(30) not null
);

insert into admin_password values ("admin123");

INSERT INTO membre (nom, prenom, categorie, email, phone, domaine, isrouge, matricule)
VALUES
    ('Dupont', 'Jean', 'Professeur', 'jean.dupont@univ.com', '5141230001', 'Mathématiques', FALSE, NULL),
    ('Martin', 'Claire', 'Etudiant', 'claire.martin@etu.com', NULL, 'Informatique', FALSE, 'ETU001'),
    ('Durand', 'Luc', 'Professeur', 'luc.durand@univ.com', '5141230003', 'Physique', TRUE, NULL),
    ('Petit', 'Marie', 'Etudiant', 'marie.petit@etu.com', NULL, 'Biologie', FALSE, 'ETU002'),
    ('Lemoine', 'Paul', 'Auxilliaire', 'paul.lemoine@staff.com', '5141230005', 'Administration', FALSE, NULL),
    ('Garcia', 'Elena', 'Professeur', 'elena.garcia@univ.com', '5141230006', 'Chimie', TRUE, NULL),
    ('Moreau', 'Nicolas', 'Etudiant', 'nicolas.moreau@etu.com', NULL, 'Économie', FALSE, 'ETU003'),
    ('Roux', 'Julie', 'Auxilliaire', 'julie.roux@staff.com', '5141230008', 'Bibliothèque', FALSE, NULL),
    ('Fournier', 'Hugo', 'Professeur', 'hugo.fournier@univ.com', '5141230009', 'Informatique', TRUE, NULL),
    ('Fontaine', 'Sophie', 'Etudiant', 'sophie.fontaine@etu.com', NULL, 'Droit', FALSE, 'ETU004'),

    ('Leclerc', 'Antoine', 'Professeur', 'antoine.leclerc@univ.com', '5141230011', 'Histoire', FALSE, NULL),
    ('Lefebvre', 'Camille', 'Etudiant', 'camille.lefebvre@etu.com', NULL, 'Philosophie', FALSE, 'ETU005'),
    ('Mercier', 'Thomas', 'Auxilliaire', 'thomas.mercier@staff.com', '5141230013', 'Laboratoire', TRUE, NULL),
    ('Faure', 'Alice', 'Professeur', 'alice.faure@univ.com', '5141230014', 'Littérature', FALSE, NULL),
    ('Girard', 'Lucas', 'Etudiant', 'lucas.girard@etu.com', NULL, 'Chimie', FALSE, 'ETU006'),
    ('Andre', 'Manon', 'Auxilliaire', 'manon.andre@staff.com', '5141230016', 'Sécurité', FALSE, NULL),
    ('Carpentier', 'Olivier', 'Professeur', 'olivier.carpentier@univ.com', '5141230017', 'Informatique', TRUE, NULL),
    ('Blanc', 'Emma', 'Etudiant', 'emma.blanc@etu.com', NULL, 'Mathématiques', FALSE, 'ETU007'),
    ('Garnier', 'Nathan', 'Auxilliaire', 'nathan.garnier@staff.com', '5141230019', 'Maintenance', FALSE, NULL),
    ('Chevalier', 'Sarah', 'Professeur', 'sarah.chevalier@univ.com', '5141230020', 'Droit', TRUE, NULL),

    ('Lopez', 'David', 'Etudiant', 'david.lopez@etu.com', NULL, 'Biologie', FALSE, 'ETU008'),
    ('Bertrand', 'Chloé', 'Professeur', 'chloe.bertrand@univ.com', '5141230022', 'Géographie', FALSE, NULL),
    ('Colin', 'Romain', 'Auxilliaire', 'romain.colin@staff.com', '5141230023', 'Administration', FALSE, NULL),
    ('Leroy', 'Anna', 'Etudiant', 'anna.leroy@etu.com', NULL, 'Philosophie', FALSE, 'ETU009'),
    ('Robin', 'Hélène', 'Professeur', 'helene.robin@univ.com', '5141230025', 'Chimie', TRUE, NULL),
    ('Morin', 'Louis', 'Auxilliaire', 'louis.morin@staff.com', '5141230026', 'Soutien technique', FALSE, NULL),
    ('Renaud', 'Inès', 'Etudiant', 'ines.renaud@etu.com', NULL, 'Économie', FALSE, 'ETU010'),
    ('Perrin', 'Victor', 'Professeur', 'victor.perrin@univ.com', '5141230028', 'Mathématiques', FALSE, NULL),
    ('Gauthier', 'Eva', 'Etudiant', 'eva.gauthier@etu.com', NULL, 'Littérature', FALSE, 'ETU011'),
    ('Barbier', 'Noah', 'Auxilliaire', 'noah.barbier@staff.com', '5141230030', 'Entretien', FALSE, NULL),

    ('Henry', 'Clara', 'Professeur', 'clara.henry@univ.com', '5141230031', 'Informatique', TRUE, NULL),
    ('Masson', 'Yanis', 'Etudiant', 'yanis.masson@etu.com', NULL, 'Chimie', FALSE, 'ETU012'),
    ('Marchand', 'Léa', 'Professeur', 'lea.marchand@univ.com', '5141230033', 'Biologie', FALSE, NULL),
    ('Renard', 'Arthur', 'Auxilliaire', 'arthur.renard@staff.com', '5141230034', 'Laboratoire', FALSE, NULL),
    ('Caron', 'Lina', 'Etudiant', 'lina.caron@etu.com', NULL, 'Physique', FALSE, 'ETU013'),
    ('Pichon', 'Adam', 'Professeur', 'adam.pichon@univ.com', '5141230036', 'Droit', FALSE, NULL),
    ('Texier', 'Emma', 'Auxilliaire', 'emma.texier@staff.com', '5141230037', 'Administration', FALSE, NULL),
    ('Gros', 'Noé', 'Etudiant', 'noe.gros@etu.com', NULL, 'Mathématiques', FALSE, 'ETU014'),
    ('Collet', 'Nora', 'Professeur', 'nora.collet@univ.com', '5141230039', 'Philosophie', TRUE, NULL),
    ('Pires', 'Ethan', 'Auxilliaire', 'ethan.pires@staff.com', '5141230040', 'Maintenance', FALSE, NULL),

    ('Jacquet', 'Léo', 'Etudiant', 'leo.jacquet@etu.com', NULL, 'Informatique', FALSE, 'ETU015'),
    ('Benoit', 'Sarah', 'Professeur', 'sarah.benoit@univ.com', '5141230042', 'Histoire', FALSE, NULL),
    ('Riviere', 'Tom', 'Auxilliaire', 'tom.riviere@staff.com', '5141230043', 'Bibliothèque', TRUE, NULL),
    ('Boucher', 'Zoé', 'Etudiant', 'zoe.boucher@etu.com', NULL, 'Économie', FALSE, 'ETU016'),
    ('Fernandez', 'Lola', 'Professeur', 'lola.fernandez@univ.com', '5141230045', 'Biologie', FALSE, NULL),
    ('Philippe', 'Nathan', 'Auxilliaire', 'nathan.philippe@staff.com', '5141230046', 'Entretien', FALSE, NULL),
    ('Guillot', 'Clément', 'Etudiant', 'clement.guillot@etu.com', NULL, 'Physique', FALSE, 'ETU017'),
    ('Dupuis', 'Alice', 'Professeur', 'alice.dupuis@univ.com', '5141230048', 'Mathématiques', FALSE, NULL),
    ('Pascal', 'Romy', 'Etudiant', 'romy.pascal@etu.com', NULL, 'Chimie', FALSE, 'ETU018'),
    ('Perrot', 'Maxime', 'Auxilliaire', 'maxime.perrot@staff.com', '5141230050', 'Sécurité', TRUE, NULL);
