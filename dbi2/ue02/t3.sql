ALTER TABLE DEPARTMENTS
    ADD "EMP_SAL_SUM" INTEGER;


UPDATE DEPARTMENTS dept
SET EMP_SAL_SUM = (SELECT COALESCE(SUM(SALARY), 0)
                   FROM DEPARTMENTS d
                            LEFT JOIN EMPLOYEES e on d.DEPARTMENT_ID = e.DEPARTMENT_ID
                   where dept.DEPARTMENT_ID = d.DEPARTMENT_ID
                   GROUP BY dept.DEPARTMENT_ID
);


CREATE OR REPLACE TRIGGER dept_emp_sal_sum
    AFTER INSERT OR UPDATE OF SALARY,DEPARTMENT_ID OR DELETE
    ON EMPLOYEES
    begin
        UPDATE DEPARTMENTS dept
        SET EMP_SAL_SUM = (SELECT COALESCE(SUM(SALARY), 0)
                           FROM DEPARTMENTS d
                                    LEFT JOIN EMPLOYEES e on d.DEPARTMENT_ID = e.DEPARTMENT_ID
                           where dept.DEPARTMENT_ID = d.DEPARTMENT_ID
                           GROUP BY dept.DEPARTMENT_ID
        );
    end;

-- INCREASING SAL OF EMP_ID = 102
-- OLD EMP_SAL_SUM = 29000 . NEW_EMP_SAL_NUM  =  62000 (remember to execute the scripts of the previous exercises in order to get an accurate result)
SELECT EMPLOYEE_ID,SALARY,DEPARTMENT_ID,JOB_ID FROM EMPLOYEES where DEPARTMENT_ID = 90;
UPDATE  EMPLOYEES SET SALARY  = 50000 WHERE EMPLOYEE_ID = 102;

SELECT * FROM DEPARTMENTS where DEPARTMENT_ID = 90;


-- REMOVE EMP with ID = 179
-- OLD EMP_SAL_SUM = 306650 . NEW_EMP_SAL_NUM  =  300450 (remember to execute the scripts of the previous exercises in order to get an accurate result)

SELECT EMPLOYEE_ID,SALARY,DEPARTMENT_ID,JOB_ID FROM EMPLOYEES where DEPARTMENT_ID = 80;
DELETE FROM  EMPLOYEES  WHERE EMPLOYEE_ID = 179;
SELECT * FROM DEPARTMENTS where DEPARTMENT_ID = 80;


-- Add a new Employee to DEPT 120
-- OLD EMP_SAL_SUM = 0 . NEW_EMP_SAL_NUM  =  10000 (remember to execute the scripts of the previous exercises in order to get an accurate result)

INSERT INTO EMPLOYEES(EMPLOYEE_ID, FIRST_NAME, LAST_NAME, EMAIL, PHONE_NUMBER, HIRE_DATE, JOB_ID, SALARY,
                      COMMISSION_PCT, MANAGER_ID, DEPARTMENT_ID)
VALUES (10005, 'Max3', 'Mustermann', 'max3@mustermann.com', '222344578', SYSDATE, 'IT_PROG', 2000, null, null, 120);
SELECT * FROM DEPARTMENTS where DEPARTMENT_ID = 120;
