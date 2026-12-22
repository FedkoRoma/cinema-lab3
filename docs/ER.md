# ER діаграма лабораторної роботи 3

```mermaid
erDiagram
    TICKETS {
        integer id PK
        text movie
        text cinema
        text show_time
        text hall
        integer seat
        text customer
        integer price_cents
        text session_key
    }
```

Предметна сутність Ticket має 8 атрибутів. `session_key` — додаткове технічне поле для нормалізованої ідентифікації показу. Пара `(session_key, seat)` унікальна. Зв’язки з іншими таблицями не потрібні для цієї лабораторної роботи. Поля обов’язкові, номер місця — 1–500, вартість — 0–99999999 копійок.
