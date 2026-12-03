#include <stdio.h>
#include <stdlib.h>
int arr[10001]={};
int main()
{
    int n;
    scanf("%d", &n);
    arr[0]=1;
    arr[1]=1;
    
    printf("%d", arr[n]);
    return 0;
}