/* User journey: list users, get one user, create a post. */

static void end_step(char *name, int expected)
{
    if (web_get_int_property(HTTP_INFO_RETURN_CODE) == expected)
        lr_end_transaction(name, LR_PASS);
    else
        lr_end_transaction(name, LR_FAIL);

    lr_think_time(1);
}

Action()
{
    lr_start_transaction("List_users");
    web_url("users",
        "URL=http://127.0.0.1:8000/users",
        "Resource=0",
        "Mode=HTTP",
        LAST);
    end_step("List_users", 200);

    lr_start_transaction("Get_user");
    web_url("user_1",
        "URL=http://127.0.0.1:8000/users/1",
        "Resource=0",
        "Mode=HTTP",
        LAST);
    end_step("Get_user", 200);

    lr_start_transaction("Create_post");
    web_custom_request("posts",
        "URL=http://127.0.0.1:8000/posts",
        "Method=POST",
        "Resource=0",
        "Mode=HTTP",
        "EncType=application/json",
        "Body={\"title\":\"test\",\"body\":\"hello\",\"userId\":1}",
        LAST);
    end_step("Create_post", 201);

    return 0;
}
