# 复制语录

``````bash

标准需求描述
为吊装平台模块新增前端鉴权接口
参考 RPC 接口 DesignHoistPlatformRpcApi 的全部方法，
在 ProjectDetInfoDesignHoistPlatformController
（路径前缀 /det/info/design-hoist-platform）中实现相同接口，
调用同一 DesignHoistPlatformService。区别：RPC 路径 /rpc-api/... 
无鉴权供服务间调用；Admin 路径 /det/info/... 需鉴权供前端调用。

如果更精简的版本：
复制 RPC 接口为 Admin 鉴权接口，Service 不变，仅路径前缀从 /rpc-api/det/ 改为 /det/info/。


思考逻辑
这就是任何 AI 都能直接理解的标准表述：谁参考谁、在哪里实现、调用什么、核心区别是什么。
````

