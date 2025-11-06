CREATE OR REPLACE PROCEDURE ADD_JOB_HISTORY(
    eid in EMPLOYEES.EMPLOYEE_ID%type,
    startDate in EMPLOYEES.HIRE_DATE%type,
    endDate in Date,
    jid in JOBS.JOB_ID%type,
    did in DEPARTMENTS.DEPARTMENT_ID%type
) AS

    deptNotFound Exception;
    jobNotFound Exception;
    empNotFound Exception;
    empCount  int;
    deptCount int;
    jobCount  int;
begin

    SELECT COUNT(*) INTO empCount from EMPLOYEES e where e.EMPLOYEE_ID = eid;
    SELECT COUNT(JOB_ID) INTO jobCount from JOBS where JOB_ID = jid;
    SELECT COUNT(DEPARTMENT_ID) INTO deptCount from DEPARTMENTS where DEPARTMENT_ID = did;
    DBMS_OUTPUT.PUT_LINE('emplyee Count ' || empCount);
    DBMS_OUTPUT.PUT_LINE('dept Count ' || deptCount);
    DBMS_OUTPUT.PUT_LINE('job count ' || jobCount);

    if empCount < 1 then
        RAISE empNotFound;
    ELSIF jobCount < 1 then
        RAISE jobNotFound;
    ELSIF deptCount < 1 then
        RAISE deptNotFound;
    Else
        INSERT INTO JOB_HISTORY(EMPLOYEE_ID, START_DATE, END_DATE, JOB_ID, DEPARTMENT_ID)
        VALUES (eid, startDate, endDate, jid, did);
    end if;
EXCEPTION
    when empNotFound then
        DBMS_OUTPUT.PUT_LINE('Emplyee not found');

    when jobNotFound then
        DBMS_OUTPUT.PUT_LINE('Job not found');

    when deptNotFound then
        DBMS_OUTPUT.PUT_LINE('Department not found');
end;
/


begin

    -- TESTING valid statement
    ADD_JOB_HISTORY(
            147,
            to_date('10.10.2020', 'dd.mm.yyyy'),
            SYSDATE,
            'AC_ACCOUNT',
            10
    );
    -- TESTING with Invalid User  ID

    ADD_JOB_HISTORY(
            1000,
            to_date('10.10.2020', 'dd.mm.yyyy'),
            SYSDATE,
            'AC_ACCOUNT',
            10
    );
    -- TESTING with Invalid JOB ID

    ADD_JOB_HISTORY(
            147,
            to_date('10.10.2020', 'dd.mm.yyyy'),
            SYSDATE,
            'AC_VERYCOOL',
            10
    );
    -- TESTING with Invalid Department ID
    ADD_JOB_HISTORY(
            147,
            to_date('10.10.2020', 'dd.mm.yyyy'),
            SYSDATE,
            'AC_ACCOUNT',
            10000
    );

end;

