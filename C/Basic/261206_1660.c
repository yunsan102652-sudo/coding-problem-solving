#include <stdio.h>
#include <string.h>
int main()
{
	char str[101]={};
	fgets(str, 101, stdin);
	for(int i=0;str[i]!='\0';i++)
	{
		
	}
	printf("%s", str);
}