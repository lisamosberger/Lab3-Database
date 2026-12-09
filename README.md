# LAB 3

## *Task 3:* Write the queries and answers
### Session on a specific day ordered by time
```sql
select * from workout_class
where weekday = 'Monday'
order by start_time;
```
*Output:*
| id | name | weekday | start\_time | max\_spots | instructor\_id |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Yoga | Monday | 09:00:00 | 15 | 1 |
| 2 | Spinning | Monday | 18:00:00 | 13 | 1 |

### Sessions with the instructors name (JOIN) 
```sql
select w.name as class_name,
       w.start_time as start_time,
       w.weekday as weekday,
       i.name as instructor from workout_class w
  join instructor i on w.instructor_id = i.id;
```
*Output:*
| class\_name | start\_time | weekday | instructor |
| :--- | :--- | :--- | :--- |
| Yoga | 09:00:00 | Monday | Ben |
| Spinning | 18:00:00 | Monday | Ben |
| Pilates | 08:00:00 | Tuesday | Ben |
| Boxing | 11:00:00 | Wednesday | Ben |

### Number of sessions per instructor (GROUP BY)
```sql
select i.name as instructor, count(w.id) as number_of_classes
from instructor i join workout_class w on i.id = w.instructor_id
group by i.id;
```
*Output:*
| instructor | number\_of\_classes |
| :--- | :--- |
| Ben | 4 |

### Instructors without any sessions (LEFT JOIN or subquery)

```sql 
select i.name as instructor
from instructor i
left join workout_class w on i.id = w.instructor_id
where w.id is null;
```
*Output:*
| instructor |
| :--- |
| Anna |

- [ ] Copy Java code in here! 

