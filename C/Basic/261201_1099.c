#include <stdio.h>
int main()
{
    int arr[11][11]={};
    int i,j,ant;
    for(i=1;i<=10;i++)
    {
        for(j=1;j<=10;j++)
        {
            scanf("%d", &arr[i][j]);
        }
    }
    i=2;
    j=2;
    for(ant=0;ant<20;ant++)
    {
        
    }
    for(i=1;i<=10;i++)
    {
        for(j=1;j<=10;j++)
        {
            printf("%d ", arr[i][j]);
        }
        printf("\n");
    }
    return 0;
}