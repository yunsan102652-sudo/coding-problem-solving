#include <stdio.h>
int main()
{
    int arr[10000001]={};

    int n,z,m,y,i;

    scanf("%d", &n);

    scanf("%d", &m);

    for(i=1; i<=m; i++)
    {
        scanf("%d", &y);
        printf("%d ", arr[y]);
    }
}