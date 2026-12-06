// #include <stdio.h>
// #include <string.h>
// int main()
// {
// 	char str[10000]={};
// 	fgets(str, 10000, stdin);
// 	for(int i=0;str[i]!='\0';i++)
// 	{
// 		if(str[i]>=97&&str[i]<=119)
// 		{
// 			str[i]+=3;
// 			printf("%c", str[i]);
// 		}
// 		else if(str[i]==120)
// 		{
// 			printf("a");
// 		}
// 		else if(str[i]==121)
// 		{
// 			printf("b");
// 		}
// 		else if(str[i]==122)
// 		{
// 			printf("c");
// 		}
// 		else if(str[i]==' ')
// 		{
// 			printf(" ");
// 		}
// 	}
// 	return 0;
// }