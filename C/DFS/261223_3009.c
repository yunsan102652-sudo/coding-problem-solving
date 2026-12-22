#include <stdio.h>
#include <stdlib.h>
int n,s;
int a[21]={};
int count = 0;
void f(int num, int sum, int cnt)
{
	
}
int main()
{
	scanf("%d %d", &n, &s);
	for(int i=0; i<n; i++)
	{
		scanf("%d", &a[i]);
	}
	f(0,0,0);
	printf("%d", count);
	return 0;
}