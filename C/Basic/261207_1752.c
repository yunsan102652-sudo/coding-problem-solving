// #include <stdio.h>
// #include <string.h>
// int main()
// {
// 	char str[21]={};
// 	scanf("%s",str);
// 	int i=0;
// 	int len=strlen(str);
// 	for(i=len-1;i>=0;i--)
// 	{
// 		printf("%c",str[i]);
// 	}
// 	return 0;
// }

// #include <stdio.h>
// #include <string.h>
// int main()
// {
// 	char str[21]={};
// 	scanf("%s",str);
// 	int i=0;
// 	int j=0;
// 	for(int i=0;str[i]!='\0';i++)
// 	{
// 		if(str[i]!='\0')
// 		{
// 			j+=1;
// 		}
// 	}
// 	for(int i=0;str[i]!='\0';i++)
// 	{
// 		printf("%c",str[j-i-1]);
// 	}
// 	return 0;
// }