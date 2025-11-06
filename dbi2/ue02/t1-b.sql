CREATE OR REPLACE TRIGGER ADD_JOB_HISTORY
    AFTER UPDATE OF JOB_ID, DEPARTMENT_ID
    ON EMPLOYEES
    FOR EACH ROW
DECLARE
    edate JOB_HISTORY.END_DATE%TYPE;
BEGIN
    SELECT MAX(END_DATE)
    INTO edate
    FROM JOB_HISTORY
    where EMPLOYEE_ID = :OLD.EMPLOYEE_ID
    order by END_DATE desc;
    INSERT INTO JOB_HISTORY(EMPLOYEE_ID, JOB_ID, START_DATE, END_DATE, DEPARTMENT_ID)
    values (:OLD.EMPLOYEE_ID, NVL(:NEW.JOB_ID, :OLD.JOB_ID), NVL(edate, :OLD.HIRE_DATE), SYSDATE,
            NVL(:NEW.DEPARTMENT_ID, :OLD.DEPARTMENT_ID));

end;



-- Employee with ID 100 doesn't have a job history. let's change his department to see if the trigger works
-- Current JOB_ID = AD_PERS, DEPT_ID = 90
UPDATE EMPLOYEES
set DEPARTMENT_ID = 60
where EMPLOYEE_ID = 100;



SELECT * FROM JOB_HISTORY;

-- Employee with ID 206 doesn't have a job history. Let's chage his JOB_ID to see if the triggers works
-- Current JOB_ID= AC_ACCOUNT
UPDATE EMPLOYEES
set JOB_ID = 'AD_PRES'
where EMPLOYEE_ID = 206;


-- Employee with ID 101 has a job history. let's change his job and his department, and see if the trigger worsk
-- Current:  JOB_ID = AD_VP, DEPARTMENT_ID = 90

UPDATE EMPLOYEES
set JOB_ID = 'AC_ACCOUNT', DEPARTMENT_ID = 60
where  EMPLOYEE_ID = 101;

