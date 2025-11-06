CREATE OR REPLACE PROCEDURE CHECK_SAL(eid in EMPLOYEES.EMPLOYEE_ID%type) AS
    empNotFound Exception;
    -- das mit Row-Type habe ich in der HTL-Leonding gelernt
    empRec EMPLOYEES%ROWTYPE;
    mgrRec EMPLOYEES%ROWTYPE;

begin
    BEGIN
        SELECT * INTO empRec FROM EMPLOYEES where EMPLOYEE_ID = eid;
    EXCEPTION
        when NO_DATA_FOUND then
            raise empNotFound;
    end;

    if empRec.MANAGER_ID is null then
        DBMS_OUTPUT.PUT_LINE('EMP has no manager');
        return;
    end if;
    SELECT * INTO mgrRec FROM EMPLOYEES where EMPLOYEE_ID = empRec.MANAGER_ID;
    if mgrRec.SALARY > empRec.SALARY then
        DBMS_OUTPUT.PUT_LINE('SAL not updated');
        return;
    end if;
    UPDATE EMPLOYEES
    set EMPLOYEEs.SALARY = mgrRec.SALARY * 1.1
    where EMPLOYEE_ID = mgrRec.EMPLOYEE_ID;
    DBMS_OUTPUT.PUT_LINE('MGR SALARY UPDATED FROM ' || empRec.SALARY || ' to ' || (mgrRec.SALARY * 1.1));


EXCEPTION
    when empNotFound then
        DBMS_OUTPUT.PUT_LINE('Emplyee does not exist ');
end;


/
begin
    -- TESTING invalid user ID
    CHECK_SAL(1000);
    -- TESTING the sal of the mgr here doesn't need to be updated
    CHECK_SAL(147);
    -- TESTING the sal of the mgr here does need to be updated
    CHECK_SAL(168);


end;
SELECT e.EMPLOYEE_ID,e.SALARY , b.EMPLOYEE_ID, b.SALARY FROM EMPLOYEES e JOIN EMPLOYEES b on b.EMPLOYEE_ID = e.MANAGER_ID where e.SALARY >= b.SALARY;