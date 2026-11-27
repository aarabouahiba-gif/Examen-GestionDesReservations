# Reservation de salles

Base de donnees H2 integree (aucun serveur MySQL, aucun mot de passe). Le fichier `data/ReservationDB.mv.db` est cree automatiquement au premier lancement du serveur, avec les tables, les utilisateurs et les salles de test.

## Mise en route rapide (Windows)
Placer `h2-2.x.x.jar` dans `lib/`, puis double-cliquer sur `start-all.bat` : compile, lance le serveur dans sa fenetre, puis ouvre la connexion.

## Mise en route detaillee
1. Placer `h2-2.x.x.jar` dans `lib/`.
2. Compiler : `compile.bat` (Windows) ou `./compile.sh`.
3. Lancer le serveur : `run-server.bat` ou `./run-server.sh`.
4. Lancer un ou plusieurs clients : `run-client.bat` ou `./run-client.sh`.
5. Tests automatiques (serveur lance) : `run-tests.bat` ou `./run-tests.sh`.

Lancer toutes les commandes depuis le dossier du projet.
Pour repartir de zero, arreter le serveur et supprimer le dossier `data`.

## Comptes
| Email | Mot de passe | Role |
|---|---|---|
| o.aarab3070@uca.ac.ma | Ouahiba | ADMIN |
| rkia.elwahidi@gmail.com | user123 | USER |
| sunduss.dah123@gmail.com | user123 | USER |
