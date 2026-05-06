# Құжаттама: Білімді тестілеу жүйесі v6

## Мақсаты
Жүйе студенттердің білімін тест арқылы тексеруге арналған. Оқытушы тест құрады, топтарға немесе жеке студентке тағайындайды. Студент тест тапсырады, нәтиже базаға сақталады.

## Рөлдер
- Student: тест тапсыру, нәтижесін көру, профиль.
- Teacher: тест, сұрақ, топ, тағайындау, итоговое.
- Admin: пайдаланушыларды басқару.

## Желілік режим
SQLite файлы ортақ папкада жатады. `app.properties` ішіндегі `db.path` екі компьютерде бірдей болуы керек.

## Use Case
Student: login, test list, pass test, result, profile.
Teacher: login, create/edit test, add/edit/delete question, create group, add students, assign test, view results.
Admin: CRUD users, roles, profile.

## Database
users, tests, questions, groups, group_students, test_assignments, results.

## Іске қосу
```powershell
mvn clean package
java -jar target\knowledge-testing-system-1.0.0.jar
```
