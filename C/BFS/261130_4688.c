// #include <stdio.h>
// #include <stdlib.h>
// int n,k,m,x,a=1,b;
// int front=-1;
// int rear=-1;
// int q[100002]={};
// int code[100002]={};
// int path[100002]={};
// int parent[100002]={};
// int question[52]={};
// int hash[1000003]={};
// char s[35]={};

// void push(int a)
// {
//     rear++;
//     q[rear]=a;
// }
// void pop()
// {
//     front++;
//     x=q[front];
// }
// void bfs(int a, int b)
// {
//     front=-1;
//     rear=-1;
//     for(int i=1;i<=n;i++)
//     {
//         parent[i]=-1;
//     }
//     push(a);
//     parent[a]=0;
//     while(front < rear)
//     {
//         int max=rear;
//         for(int i=front+1;i<=max;i++)
//         {
//             pop();
//             for(int j=0;j<k;j++)
//             {
//                 int next=code[x]^(1<<j);
//                 int h=next%1000003;

//                 while(hash[h]!=0 && code[hash[h]]!=next)
//                 {
//                     h=(h+1)%1000003;
//                 }

//                 int idx=hash[h];

//                 if(idx!=0 && parent[idx]==-1)
//                 {
//                     parent[idx]=x;
//                     push(idx);
//                 }
//             }
//         }
//     }
// }
// int main()
// {
//     scanf("%d %d", &n, &k);
//     for(int i=1;i<=n;i++)
//     {
//         scanf("%s", s);
//         code[i]=strtol(s, NULL, 2);

//         int h=code[i]%1000003;
//         while(hash[h]!=0)
//         {
//             h=(h+1)%1000003;
//         }
//         hash[h]=i;
//     }
//     scanf("%d", &m);
//     for(int i=0;i<m;i++)
//     {
//         scanf("%d", &question[i]);
//     }
//     bfs(a,0);
//     for(int i=0;i<m;i++)
//     {
//         b=question[i];
//         if(parent[b]!=-1)
//         {
//             int count=0;
//             int now=b;
//             while(now!=0)
//             {
//                 path[count]=now;
//                 count++;
//                 now=parent[now];
//             }
//             for(int j=count-1;j>=0;j--)
//             {
//                 printf("%d ", path[j]);
//             }
//             printf("\n");
//         }
//         else
//         {
//             printf("-1\n");
//         }
//     }
//     return 0;
// }

//이렇게 하면 시간 초과남(밑에 코드)

// #include <stdio.h>
// #include <stdlib.h>
// int n,k,m,x,a=1,b;
// int front=-1;
// int rear=-1;
// int q[100002]={};
// int code[100002]={};
// int path[100002]={};
// int parent[100002]={};
// int question[52]={};
// char s[35]={};
// void push(int a)
// {
// 	rear++;
// 	q[rear]=a;
// }
// void pop()
// {
// 	front++;
// 	x=q[front];
// }
// int bfs(int a, int b)
// {
// 	front=-1;
// 	rear=-1;
// 	for(int i=1;i<=n;i++)
// 	{
// 		parent[i]=-1;
// 	}
// 	push(a);
// 	parent[a]=0;
// 	while(front < rear)
// 	{
// 		int max=rear;
// 		for(int i=front+1;i<=max;i++)
// 		{
// 			pop();
// 			for(int j=1;j<=n;j++)//처음부터 다 검사를 해서 오래걸림
// 			{
// 				if(parent[j]==-1)
// 				{
// 					int temp = code[j] ^ code[x];
// 					int count=0;
// 					while(temp > 0)
// 					{
// 						if(temp%2==1)
// 						{
// 							count++;
// 						}
// 						temp=temp/2;
// 					}
// 					if(count==1)
// 					{
// 						parent[j]=x;
// 						push(j);
// 					}
// 				}
// 			}
// 		}
// 	}
// }
// int main()
// {
// 	scanf("%d %d", &n, &k);
// 	for(int i=1;i<=n;i++)
// 	{
// 		scanf("%s", s);
// 		code[i]=strtol(s, NULL, 2);
// 	}
// 	scanf("%d", &m);
// 	for(int i=0;i<m;i++)
// 	{
// 		scanf("%d", &question[i]);
// 	}
// 	bfs(a,0);
// 	for(int i=0;i<m;i++)
// 	{
// 		b=question[i];
// 		if(parent[b]!=-1)//넣을려는 자리가 -1이 아니면 하나 올려서 저장
// 		{
// 			int count=0;
// 			int now=b;
// 			while(now!=0)
// 			{
// 				path[count]=now;
// 				count++;
// 				now=parent[now];
// 			}
// 			for(int j=count-1;j>=0;j--)
// 			{
// 				printf("%d ", path[j]);
// 			}
// 			printf("\n");
// 		}
// 		else
// 		{
// 			printf("-1\n");
// 		}
// 	}
// 	return 0;
// }