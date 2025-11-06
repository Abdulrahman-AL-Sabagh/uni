CREATE OR REPLACE PROCEDURE ADD_JOB(
    id in JOBS.JOB_ID%type,
    title in JOBS.JOB_TITLE%type,
    min_sal in JOBS.MIN_SALARY%type,
    max_sal in JOBS.MAX_SALARY%type) IS
    title_exists integer;
    invalid_Title EXCEPTION;
    invalid_Id EXCEPTION;
    invalid_Sal EXCEPTION;
begin
    SELECT COUNT(*)
    INTO title_exists
    FROM JOBS
    WHERE JOB_TITLE = title;

    IF min_sal > max_sal THEN
        raise invalid_Sal;

    ELSIF title_exists > 0 THEN
        raise invalid_Title;

    ELSIF NOT REGEXP_LIKE(id, '^[[:alnum:]]{2}_[[:alnum:]]{1,7}$') THEN
        raise invalid_Id;

    ELSE
        INSERT INTO JOBS (JOB_ID, JOB_TITLE, MIN_SALARY, MAX_SALARY)
        VALUES (UPPER(id), title, min_sal, max_sal);
        DBMS_OUTPUT.PUT_LINE('Job inserted successfully.');
    END IF;

EXCEPTION
    when invalid_Title THEN
        DBMS_OUTPUT.PUT_LINE('Title already exists');
    when invalid_Id THEN
        DBMS_OUTPUT.PUT_LINE('Invalid ID format');
    when invalid_Sal THEN
        DBMS_OUTPUT.PUT_LINE('Min Salary is larger than the Max Salary');

END;

/

BEGIN

    ADD_JOB('EP_MGR', 'Employee Manager', 500, 1000);

    ADD_JOB('EP_MGR', 'Employee Manager', 400, 301);
    ADD_JOB('a', 'Customer Service Manager', 400, 1000);
    -- Inserting the same value again to check if title validation works
    ADD_JOB('EP_MGR', 'Employee Manager', 500, 1000);

    COMMIT;

end;
