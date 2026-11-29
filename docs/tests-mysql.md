# Vérification d'intégration MySQL

Docker Desktop et le client MySQL ne sont pas présents sur la machine examinée. Le test MySQL est donc prêt à être lancé contre un serveur MySQL local, mais n'a pas été exécuté ici. Les tests ordinaires utilisent H2 en mode MySQL; ils ne sont pas présentés comme une validation MySQL réelle.

## Préparation locale

1. Installer et démarrer MySQL Server 8.x séparément, puis ouvrir une session administrateur MySQL.
2. Créer une base et un compte réservés au test :

```sql
CREATE DATABASE services_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'services_app'@'localhost' IDENTIFIED BY 'local-test-password';
GRANT ALL PRIVILEGES ON services_test.* TO 'services_app'@'localhost';
```

3. Depuis PowerShell, à la racine du dépôt, définir les variables locales (ne pas les commiter) et lancer le test :

```powershell
$env:MYSQL_TEST_URL = 'jdbc:mysql://localhost:3306/services_test?serverTimezone=UTC'
$env:MYSQL_TEST_USERNAME = 'services_app'
$env:MYSQL_TEST_PASSWORD = 'local-test-password'
& 'C:\Users\Amal\.maven\maven-3.10.2\bin\mvn.cmd' -f backend\pom.xml -Dmysql.integration=true -Dtest=MySqlSchemaIntegrationTest test
```

La configuration `application-mysql-test.yml` active Flyway et `ddl-auto: validate`. Le test conditionnel `MySqlSchemaIntegrationTest` s'exécute seulement lorsque `-Dmysql.integration=true` est transmis; il vérifie que Flyway a créé les tables centrales de la partie Client. Le test ne démarre pas de conteneur et ne remplace pas un test end-to-end Docker.

## Contrôle après exécution

- Résultat attendu : `MySqlSchemaIntegrationTest` terminé sans erreur, table Flyway en version `1` et schéma JPA validé.
- En cas d'échec, vérifier l'état du service MySQL, l'accès `localhost`, le nom de base, les identifiants locaux et les privilèges SQL.
- Supprimer la base de test après usage si elle n'est plus nécessaire. Ne pas réutiliser cette base ni le compte pour des données réelles.

La validation effectuée dans cette session reste `mvn verify` avec H2/Flyway. Une exécution réussie du test ci-dessus est requise avant d'affirmer que l'intégration a été testée sur MySQL.
