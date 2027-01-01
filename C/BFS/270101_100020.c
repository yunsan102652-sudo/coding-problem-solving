#include<stdio.h>
#include<stdlib.h>
int n;
char arr[12]={};
void f(int num, int sum, int now, int sign)
{
    if(num==n)
    {
        sum += sign * now;
        if(sum==0)
        {
            printf("1");
            if(now>1)
            {
                printf("%c", arr[1]);
            }
            f();
        }
    }
}
int main()
{
    scanf("%d",&n);
    f();
    return 0;
}