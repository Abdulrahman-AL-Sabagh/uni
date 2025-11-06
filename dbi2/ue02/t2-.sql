CREATE OR REPLACE TRIGGER it_jobs_trigger
    BEFORE DELETE OR INSERT OR UPDATE
    ON EMPLOYEES
    FOR EACH ROW
DECLARE

BEGIN


    if DELETING and :OLD.JOB_ID = 'IT_PROG' then
        raise_application_error(-20001, 'CAN NOT DELETE AN EMPLOYEE WITH AN ID OF IT_PROG ');
    end if;


    if UPDATING and :OLD.JOB_ID = 'IT_PROG' then
        if :NEW.JOB_ID <> 'IT_PROG' and :NEW.SALARY < :OLD.SALARY + 2000 then
            :NEW.SALARY := :OLD.SALARY + 2000;

        elsif :NEW.SALARY < :OLD.SALARY then
            :NEW.SALARY := :OLD.SALARY;
        end if;
    end if;

    if INSERTING and :NEW.SALARY < 10000 and :NEW.JOB_ID = 'IT_PROG' then
        :NEW.SALARY := 10000;
    end if;

end;


DELETE
FROM EMPLOYEES
where JOB_ID = 'IT_PROG';
SELECT *
FROM EMPLOYEES
where JOB_ID = 'IT_PROG';


-- Trying to decrease the salary of EMP_ID = 103, should not work
UPDATE EMPLOYEES
set SALARY = 0
where EMPLOYEE_ID = 103;

-- Trying to increase the salary of the same Emplyee Should work
UPDATE EMPLOYEES
set SALARY = 20000
where EMPLOYEE_ID = 103;

-- Trying to change job_id of 103. New SALARY should be 22000
UPDATE EMPLOYEES
set JOB_ID = 'IT_PROG'
where EMPLOYEE_ID = 103;
SELECT *
FROM EMPLOYEES
where EMPLOYEES.EMPLOYEE_ID = 103;

INSERT INTO EMPLOYEES(EMPLOYEE_ID, FIRST_NAME, LAST_NAME, EMAIL, PHONE_NUMBER, HIRE_DATE, JOB_ID, SALARY,
                      COMMISSION_PCT, MANAGER_ID, DEPARTMENT_ID)
VALUES (1001, 'Susie', 'Sonne', 'susie@mustermann.com', '333333333', SYSDATE, 'IT_PROG', 2000, null, null, 90);