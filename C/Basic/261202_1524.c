#include <stdio.h>
int main()
{
    int arr[10][10]={};
    int i,j,r,c,t;
    for(i=0;i<9;i++)
    {
        for(j=0;j<9;j++)
        {
            scanf("%d", &arr[i][j]);
        }
    }
    scanf("%d %d", &r, &c);
    r-=1;
    c-=1;
    t = 0;
    for(i=r-1;i<=r+1;i++)
    {
        for(j=c-1;j<=c+1;j++)
        {
            
        }
    }
    printf("%d", t);
    return 0;
}